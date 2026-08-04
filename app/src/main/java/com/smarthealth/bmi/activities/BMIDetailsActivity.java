package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.utils.BMICategory;

public class BMIDetailsActivity extends AppCompatActivity {
    private TextView tvBmiValue, tvCategory, tvDescription, tvHeight, tvWeight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmi_details);

        tvBmiValue = findViewById(R.id.tvDetailBmiValue);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvHeight = findViewById(R.id.tvDetailHeight);
        tvWeight = findViewById(R.id.tvDetailWeight);

        double bmi = getIntent().getDoubleExtra("BMI", 0.0);
        String categoryStr = getIntent().getStringExtra("CATEGORY");
        double heightCm = getIntent().getDoubleExtra("HEIGHT_CM", 0.0);
        double weightKg = getIntent().getDoubleExtra("WEIGHT_KG", 0.0);

        BMICategory category;
        try {
            category = BMICategory.valueOf(categoryStr != null ? categoryStr : "HEALTHY");
        } catch (Exception e) {
            category = BMICategory.HEALTHY;
        }

        tvBmiValue.setText(String.format("%.1f", bmi));
        tvCategory.setText(category.name());
        tvDescription.setText(getCategoryDescription(category));

        if (heightCm > 0) {
            tvHeight.setText(String.format("%.0f cm", heightCm));
        }
        if (weightKg > 0) {
            tvWeight.setText(String.format("%.1f kg", weightKg));
        }

        Button btnBack = findViewById(R.id.btnBackToResult);
        btnBack.setOnClickListener(v -> finish());
    }

    private String getCategoryDescription(BMICategory category) {
        switch (category) {
            case UNDERWEIGHT:
                return getString(R.string.desc_underweight);
            case HEALTHY:
                return getString(R.string.desc_healthy);
            case OVERWEIGHT:
                return getString(R.string.desc_overweight);
            case OBESE:
                return getString(R.string.desc_obese);
            default:
                return "";
        }
    }
}
