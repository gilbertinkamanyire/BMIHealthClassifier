package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.User;

public class SignupActivity extends AppCompatActivity {
    private EditText etName, etAge, etEmail, etPassword, etConfirmPassword;
    private RadioGroup rgGender;
    private CheckBox cbTerms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        etName = findViewById(R.id.etSignupName);
        etAge = findViewById(R.id.etSignupAge);
        etEmail = findViewById(R.id.etSignupEmail);
        etPassword = findViewById(R.id.etSignupPassword);
        etConfirmPassword = findViewById(R.id.etSignupConfirmPassword);
        rgGender = findViewById(R.id.rgSignupGender);
        cbTerms = findViewById(R.id.cbTerms);

        findViewById(R.id.btnSignupCreate).setOnClickListener(v -> attemptSignup());
        findViewById(R.id.tvSignupLoginLink).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptSignup() {
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(ageStr) ||
                TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, R.string.error_passwords_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, R.string.error_accept_terms, Toast.LENGTH_SHORT).show();
            return;
        }

        int genderId = rgGender.getCheckedRadioButtonId();
        if (genderId == -1) {
            Toast.makeText(this, R.string.error_select_gender, Toast.LENGTH_SHORT).show();
            return;
        }
        String gender = genderId == R.id.rbSignupMale ? "Male" : "Female";
        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_invalid_age, Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                User existing = DatabaseClient.getInstance(this)
                        .getAppDatabase().userDao().getByEmail(email);
                if (existing != null) {
                    runOnUiThread(() -> Toast.makeText(this, R.string.error_email_exists, Toast.LENGTH_SHORT).show());
                    return;
                }

                User user = new User();
                user.name = name;
                user.gender = gender;
                user.age = age;
                user.email = email;
                user.password = password;

                DatabaseClient.getInstance(this).getAppDatabase().userDao().insert(user);
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.signup_success, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, SetSecurityQuestionsActivity.class);
                    intent.putExtra("signup_email", email);
                    startActivity(intent);
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Signup failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
