package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.User;
import com.smarthealth.bmi.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, CalculatorActivity.class));
            finish();
            return;
        }

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tvLoginSignupLink).setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
        });
        findViewById(R.id.tvForgotPassword).setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPasswordActivity.class));
        });
    }

    private void attemptLogin() {
        String email = ((android.widget.EditText) findViewById(R.id.etLoginEmail)).getText().toString().trim();
        String password = ((android.widget.EditText) findViewById(R.id.etLoginPassword)).getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            User user = DatabaseClient.getInstance(this)
                    .getAppDatabase().userDao().getByEmail(email);
            if (user == null || !password.equals(user.password)) {
                runOnUiThread(() -> Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show());
                return;
            }
            sessionManager.saveLogin(user.id, user.email);
            runOnUiThread(() -> {
                startActivity(new Intent(this, CalculatorActivity.class));
                finish();
            });
        }).start();
    }
}
