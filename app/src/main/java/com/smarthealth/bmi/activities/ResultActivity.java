package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.smarthealth.bmi.R;
import com.smarthealth.bmi.utils.BMICategory;
import com.smarthealth.bmi.utils.BottomNavHelper;

import java.util.HashMap;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {
    private com.smarthealth.bmi.utils.GaugeView gaugeView;
    private Map<BMICategory, Integer> tipMap;
    private double bmi;
    private BMICategory category;
    private double heightCm;
    private double weightKg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        gaugeView = findViewById(R.id.gaugeBmi);
        TextView tvScore = findViewById(R.id.tvBmiScore);

        bmi = getIntent().getDoubleExtra("BMI", 22.0);
        String categoryStr = getIntent().getStringExtra("CATEGORY");
        heightCm = getIntent().getDoubleExtra("HEIGHT_CM", 0.0);
        weightKg = getIntent().getDoubleExtra("WEIGHT_KG", 0.0);

        try {
            category = BMICategory.valueOf(categoryStr != null ? categoryStr : "HEALTHY");
        } catch (Exception e) {
            category = BMICategory.HEALTHY;
        }

        tvScore.setText("Your BMI: " + String.format("%.1f", bmi) + " (" + categoryToString(category) + ")");
        gaugeView.setBmiScore((float) bmi);

        tipMap = new HashMap<>();
        tipMap.put(BMICategory.UNDERWEIGHT, R.string.tip_underweight);
        tipMap.put(BMICategory.HEALTHY, R.string.tip_healthy);
        tipMap.put(BMICategory.OVERWEIGHT, R.string.tip_overweight);
        tipMap.put(BMICategory.OBESE, R.string.tip_obese);

        TextView tvTips = findViewById(R.id.tvHealthTips);
        int tipRes = tipMap.getOrDefault(category, R.string.tip_healthy);
        tvTips.setText(tipRes);

        findViewById(R.id.btnViewDetails).setOnClickListener(v -> {
            Intent intent = new Intent(this, BMIDetailsActivity.class);
            intent.putExtra("BMI", bmi);
            intent.putExtra("CATEGORY", category.name());
            intent.putExtra("HEIGHT_CM", heightCm);
            intent.putExtra("WEIGHT_KG", weightKg);
            startActivity(intent);
        });

        findViewById(R.id.btnRefresh).setOnClickListener(v -> {
            startActivity(new Intent(this, CalculatorActivity.class));
            finish();
        });

        findViewById(R.id.btnBackToLogs).setOnClickListener(v -> {
            startActivity(new Intent(this, LogsActivity.class));
        });

        BottomNavigationView navView = findViewById(R.id.bottom_navigation);
        BottomNavHelper.setup(this, navView, R.id.nav_calculator);
    }

    private String categoryToString(BMICategory category) {
        switch (category) {
            case UNDERWEIGHT: return "UNDERWEIGHT";
            case HEALTHY: return "HEALTHY";
            case OVERWEIGHT: return "OVERWEIGHT";
            case OBESE: return "OBESE";
            default: return "HEALTHY";
        }
    }
}
