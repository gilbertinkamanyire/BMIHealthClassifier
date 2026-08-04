package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.User;

public class SetSecurityQuestionsActivity extends AppCompatActivity {
    private Spinner spQuestion1, spQuestion2, spQuestion3;
    private EditText etAnswer1, etAnswer2, etAnswer3;
    private Button btnSaveQuestions, btnBack;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_security_questions);

        userEmail = getIntent().getStringExtra("signup_email");

        spQuestion1 = findViewById(R.id.spQuestion1);
        spQuestion2 = findViewById(R.id.spQuestion2);
        spQuestion3 = findViewById(R.id.spQuestion3);
        etAnswer1 = findViewById(R.id.etAnswer1);
        etAnswer2 = findViewById(R.id.etAnswer2);
        etAnswer3 = findViewById(R.id.etAnswer3);
        btnSaveQuestions = findViewById(R.id.btnSaveQuestions);
        btnBack = findViewById(R.id.btnBackToSignup);

        String[] questions = getResources().getStringArray(R.array.security_questions);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, questions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spQuestion1.setAdapter(adapter);
        spQuestion2.setAdapter(adapter);
        spQuestion3.setAdapter(adapter);

        spQuestion1.setSelection(1);
        spQuestion2.setSelection(2);
        spQuestion3.setSelection(3);

        btnSaveQuestions.setOnClickListener(v -> saveQuestions());
        btnBack.setOnClickListener(v -> finish());
    }

    private void saveQuestions() {
        String answer1 = etAnswer1.getText().toString().trim();
        String answer2 = etAnswer2.getText().toString().trim();
        String answer3 = etAnswer3.getText().toString().trim();

        if (TextUtils.isEmpty(answer1) || TextUtils.isEmpty(answer2) || TextUtils.isEmpty(answer3)) {
            Toast.makeText(this, R.string.error_security_questions_incomplete, Toast.LENGTH_SHORT).show();
            return;
        }

        String q1 = spQuestion1.getSelectedItem().toString();
        String q2 = spQuestion2.getSelectedItem().toString();
        String q3 = spQuestion3.getSelectedItem().toString();

        btnSaveQuestions.setEnabled(false);

        new Thread(() -> {
            try {
                User user = DatabaseClient.getInstance(this)
                        .getAppDatabase().userDao().getByEmail(userEmail);
                if (user != null) {
                    user.securityQuestion = q1;
                    user.securityAnswer = answer1;
                    user.securityQuestion2 = q2;
                    user.securityAnswer2 = answer2;
                    user.securityQuestion3 = q3;
                    user.securityAnswer3 = answer3;
                    DatabaseClient.getInstance(this).getAppDatabase().userDao().update(user);
                }
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.questions_saved, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnSaveQuestions.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}
