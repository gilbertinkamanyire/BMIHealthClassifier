package com.smarthealth.bmi.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.User;
import com.smarthealth.bmi.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditProfileActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private int userId;
    private EditText etEditName, etEditEmail, etEditHeight, etEditDob;
    private long dobTimestamp = 0;
    private final SimpleDateFormat dobFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        etEditName = findViewById(R.id.etEditName);
        etEditEmail = findViewById(R.id.etEditEmail);
        etEditHeight = findViewById(R.id.etEditHeight);
        etEditDob = findViewById(R.id.etEditDob);

        loadUser();

        etEditDob.setOnClickListener(v -> showDatePicker());

        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnCancelEdit).setOnClickListener(v -> finish());
    }

    private void loadUser() {
        new Thread(() -> {
            User user = DatabaseClient.getInstance(this).getAppDatabase().userDao().getById(userId);
            if (user != null) {
                runOnUiThread(() -> {
                    etEditName.setText(user.name);
                    etEditEmail.setText(user.email);
                    if (user.heightCm > 0) {
                        etEditHeight.setText(String.valueOf((int) user.heightCm));
                    }
                    if (user.dateOfBirth > 0) {
                        dobTimestamp = user.dateOfBirth;
                        etEditDob.setText(dobFormat.format(user.dateOfBirth));
                    }
                });
            }
        }).start();
    }

    private void showDatePicker() {
        final Calendar cal = Calendar.getInstance();
        if (dobTimestamp > 0) {
            cal.setTimeInMillis(dobTimestamp);
        }
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(this,
                (view, selYear, selMonth, selDay) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(selYear, selMonth, selDay, 0, 0, 0);
                    dobTimestamp = selected.getTimeInMillis();
                    etEditDob.setText(dobFormat.format(selected.getTime()));
                }, year, month, day);
        dpd.show();
    }

    private void saveProfile() {
        String name = etEditName.getText().toString().trim();
        String email = etEditEmail.getText().toString().trim();
        String heightStr = etEditHeight.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(heightStr)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        double height;
        try {
            height = Double.parseDouble(heightStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        if (height <= 0) {
            Toast.makeText(this, R.string.error_invalid_values, Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            User user = DatabaseClient.getInstance(this).getAppDatabase().userDao().getById(userId);
            if (user != null) {
                user.name = name;
                user.email = email;
                user.heightCm = height;
                user.dateOfBirth = dobTimestamp;
                DatabaseClient.getInstance(this).getAppDatabase().userDao().update(user);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }).start();
    }
}
