package com.smarthealth.bmi.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.utils.BMICalculator;
import com.smarthealth.bmi.utils.BMICategory;
import com.smarthealth.bmi.utils.DateUtils;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.HealthLog;
import com.smarthealth.bmi.utils.SessionManager;

public class LogDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_detail);

        SessionManager sessionManager = new SessionManager(this);
        int logId = getIntent().getIntExtra("LOG_ID", -1);

        new Thread(() -> {
            HealthLog log = DatabaseClient.getInstance(this)
                    .getAppDatabase().healthLogDao().getById(logId);
            runOnUiThread(() -> bind(log));
        }).start();

        findViewById(R.id.btnDetailBack).setOnClickListener(v -> finish());
    }

    private void bind(HealthLog log) {
        if (log == null) return;

        ((TextView) findViewById(R.id.tvDetailDate)).setText(DateUtils.formatDate(log.date));
        ((TextView) findViewById(R.id.tvDetailHeight)).setText("Height: " + String.format("%.1f", log.heightCm) + " cm");
        ((TextView) findViewById(R.id.tvDetailWeight)).setText("Weight: " + String.format("%.1f", log.weightKg) + " kg");
        ((TextView) findViewById(R.id.tvDetailBmi)).setText("BMI: " + String.format("%.1f", log.bmi));

        BMICategory category;
        try {
            category = BMICategory.valueOf(log.category != null ? log.category : "HEALTHY");
        } catch (Exception e) {
            category = BMICalculator.getCategory(log.bmi);
        }
        ((TextView) findViewById(R.id.tvDetailCategory)).setText("Category: " + category.name());

        String notes = log.notes;
        if (notes == null || notes.trim().isEmpty()) {
            notes = getString(R.string.no_notes);
        }
        ((TextView) findViewById(R.id.tvDetailNotes)).setText(notes);
    }
}
