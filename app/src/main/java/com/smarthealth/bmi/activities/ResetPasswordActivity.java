package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.User;

public class ResetPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        String email = getIntent().getStringExtra("reset_email");

        findViewById(R.id.btnResetPassword).setOnClickListener(v -> resetPassword(email));
        findViewById(R.id.btnBackToLoginFromReset).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void resetPassword(String email) {
        String newPassword = ((android.widget.EditText) findViewById(R.id.etNewPassword)).getText().toString().trim();
        String confirmPassword = ((android.widget.EditText) findViewById(R.id.etConfirmPassword)).getText().toString().trim();

        if (TextUtils.isEmpty(newPassword) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, R.string.error_password_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            User user = DatabaseClient.getInstance(this).getAppDatabase().userDao().getByEmail(email);
            if (user != null) {
                user.password = newPassword;
                DatabaseClient.getInstance(this).getAppDatabase().userDao().update(user);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.password_reset_success, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });
        }).start();
    }
}
