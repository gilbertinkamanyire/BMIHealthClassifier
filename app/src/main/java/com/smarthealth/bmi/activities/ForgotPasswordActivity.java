package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.User;

public class ForgotPasswordActivity extends AppCompatActivity {
    private EditText etForgotEmail, etAnswer1, etAnswer2, etAnswer3;
    private TextView tvSecurityQuestion, tvSecurityQuestion2, tvSecurityQuestion3;
    private Button btnSendReset;
    private boolean isVerifying = false;
    private String pendingEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etForgotEmail = findViewById(R.id.etForgotEmail);
        tvSecurityQuestion = findViewById(R.id.tvSecurityQuestion);
        tvSecurityQuestion2 = findViewById(R.id.tvSecurityQuestion2);
        tvSecurityQuestion3 = findViewById(R.id.tvSecurityQuestion3);
        etAnswer1 = findViewById(R.id.etSecurityAnswer);
        etAnswer2 = findViewById(R.id.etSecurityAnswer2);
        etAnswer3 = findViewById(R.id.etSecurityAnswer3);
        btnSendReset = findViewById(R.id.btnSendReset);

        tvSecurityQuestion.setVisibility(View.GONE);
        tvSecurityQuestion2.setVisibility(View.GONE);
        tvSecurityQuestion3.setVisibility(View.GONE);
        etAnswer1.setVisibility(View.GONE);
        etAnswer2.setVisibility(View.GONE);
        etAnswer3.setVisibility(View.GONE);

        btnSendReset.setOnClickListener(v -> {
            if (!isVerifying) {
                lookupEmail();
            } else {
                verifyAnswers();
            }
        });
        findViewById(R.id.btnBackToLogin).setOnClickListener(v -> finish());
    }

    private void lookupEmail() {
        String email = etForgotEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        isVerifying = true;
        btnSendReset.setEnabled(false);

        new Thread(() -> {
            try {
                User user = DatabaseClient.getInstance(this)
                        .getAppDatabase().userDao().getByEmail(email);
                if (user == null) {
                    runOnUiThread(() -> {
                        isVerifying = false;
                        btnSendReset.setEnabled(true);
                        Toast.makeText(this, R.string.error_email_not_found, Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                pendingEmail = email;
                runOnUiThread(() -> {
                    tvSecurityQuestion.setText(user.securityQuestion);
                    tvSecurityQuestion2.setText(user.securityQuestion2);
                    tvSecurityQuestion3.setText(user.securityQuestion3);
                    etForgotEmail.setEnabled(false);
                    tvSecurityQuestion.setVisibility(View.VISIBLE);
                    tvSecurityQuestion2.setVisibility(View.VISIBLE);
                    tvSecurityQuestion3.setVisibility(View.VISIBLE);
                    etAnswer1.setVisibility(View.VISIBLE);
                    etAnswer2.setVisibility(View.VISIBLE);
                    etAnswer3.setVisibility(View.VISIBLE);
                    btnSendReset.setText(R.string.verify_and_reset);
                    isVerifying = false;
                    btnSendReset.setEnabled(true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    isVerifying = false;
                    btnSendReset.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void verifyAnswers() {
        String answer1 = etAnswer1.getText().toString().trim();
        String answer2 = etAnswer2.getText().toString().trim();
        String answer3 = etAnswer3.getText().toString().trim();

        if (TextUtils.isEmpty(answer1) || TextUtils.isEmpty(answer2) || TextUtils.isEmpty(answer3)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        isVerifying = true;
        btnSendReset.setEnabled(false);

        new Thread(() -> {
            try {
                User user = DatabaseClient.getInstance(this)
                        .getAppDatabase().userDao().getByEmail(pendingEmail);
                if (user != null &&
                        answer1.equalsIgnoreCase(user.securityAnswer) &&
                        answer2.equalsIgnoreCase(user.securityAnswer2) &&
                        answer3.equalsIgnoreCase(user.securityAnswer3)) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, R.string.reset_code_sent, Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
                        intent.putExtra("reset_email", pendingEmail);
                        startActivity(intent);
                        finish();
                    });
                } else {
                    runOnUiThread(() -> {
                        isVerifying = false;
                        btnSendReset.setEnabled(true);
                        Toast.makeText(this, R.string.error_invalid_answer, Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    isVerifying = false;
                    btnSendReset.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}
