package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.HealthLog;
import com.smarthealth.bmi.utils.BMICalculator;
import com.smarthealth.bmi.utils.BMICategory;
import com.smarthealth.bmi.utils.BottomNavHelper;
import com.smarthealth.bmi.utils.SessionManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class CalculatorActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private boolean isHeightCm = true;
    private boolean isWeightKg = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        RadioGroup rgHeightUnit = findViewById(R.id.rgHeightUnit);
        RadioGroup rgWeightUnit = findViewById(R.id.rgWeightUnit);

        rgHeightUnit.setOnCheckedChangeListener((group, checkedId) -> {
            isHeightCm = checkedId == R.id.rbHeightCm;
            ((android.widget.EditText) findViewById(R.id.etHeightValue)).setHint(isHeightCm ? getString(R.string.height_cm) : getString(R.string.height_ft));
        });
        rgWeightUnit.setOnCheckedChangeListener((group, checkedId) -> {
            isWeightKg = checkedId == R.id.rbWeightKg;
            ((android.widget.EditText) findViewById(R.id.etWeightValue)).setHint(isWeightKg ? getString(R.string.weight_kg) : getString(R.string.weight_lbs));
        });

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.btnViewLogs).setOnClickListener(v -> {
            startActivity(new Intent(this, LogsActivity.class));
        });

        BottomNavigationView navView = findViewById(R.id.bottom_navigation);
        BottomNavHelper.setup(this, navView, R.id.nav_calculator);
    }

    private void calculate() {
        int genderId = ((RadioGroup) findViewById(R.id.rgGender)).getCheckedRadioButtonId();
        if (genderId == -1) {
            Toast.makeText(this, R.string.error_select_gender, Toast.LENGTH_SHORT).show();
            return;
        }

        String heightVal = ((android.widget.EditText) findViewById(R.id.etHeightValue)).getText().toString().trim();
        String weightVal = ((android.widget.EditText) findViewById(R.id.etWeightValue)).getText().toString().trim();

        if (TextUtils.isEmpty(heightVal) || TextUtils.isEmpty(weightVal)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        double height, weight;
        try {
            height = Double.parseDouble(heightVal);
            weight = Double.parseDouble(weightVal);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        if (height <= 0 || weight <= 0) {
            Toast.makeText(this, R.string.error_invalid_values, Toast.LENGTH_SHORT).show();
            return;
        }

        final double[] bmiArr = new double[1];
        final double[] heightCmArr = new double[1];
        final double[] weightKgArr = new double[1];

        if (isHeightCm && isWeightKg) {
            bmiArr[0] = BMICalculator.calculateMetric(weight, height);
            heightCmArr[0] = height;
            weightKgArr[0] = weight;
        } else if (!isHeightCm && !isWeightKg) {
            double inches = height * 12.0;
            bmiArr[0] = BMICalculator.calculateImperial(weight, inches);
            heightCmArr[0] = inches * 2.54;
            weightKgArr[0] = weight * 0.45359237;
        } else if (!isHeightCm && isWeightKg) {
            double inches = height * 12.0;
            double lbs = weight * 2.20462262;
            bmiArr[0] = BMICalculator.calculateImperial(lbs, inches);
            heightCmArr[0] = inches * 2.54;
            weightKgArr[0] = weight;
        } else {
            double inches = height / 2.54;
            bmiArr[0] = BMICalculator.calculateImperial(weight, inches);
            heightCmArr[0] = height;
            weightKgArr[0] = weight * 0.45359237;
        }

        BMICategory category = BMICalculator.getCategory(bmiArr[0]);

        new Thread(() -> {
            int userId = sessionManager.getUserId();
            HealthLog latest = DatabaseClient.getInstance(this)
                    .getAppDatabase().healthLogDao().getLatestByUser(userId);

            double weightChangeKg = 0.0;
            if (latest != null) {
                weightChangeKg = weightKgArr[0] - latest.weightKg;
            }

            long now = System.currentTimeMillis();
            HealthLog log = new HealthLog();
            log.userId = userId;
            log.date = now;
            log.bmi = bmiArr[0];
            log.weightKg = weightKgArr[0];
            log.weightChangeKg = weightChangeKg;
            log.heightCm = heightCmArr[0];
            log.category = category.name();

            DatabaseClient.getInstance(this).getAppDatabase().healthLogDao().insert(log);

            runOnUiThread(() -> {
                Intent intent = new Intent(this, ResultActivity.class);
                intent.putExtra("BMI", bmiArr[0]);
                intent.putExtra("CATEGORY", category.name());
                intent.putExtra("HEIGHT_CM", heightCmArr[0]);
                intent.putExtra("WEIGHT_KG", weightKgArr[0]);
                startActivity(intent);
            });
        }).start();
    }
}
