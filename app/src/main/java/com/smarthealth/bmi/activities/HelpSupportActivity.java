package com.smarthealth.bmi.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;

public class HelpSupportActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_page);
        ((TextView) findViewById(R.id.tvPageTitle)).setText(R.string.help_support_title);
        ((TextView) findViewById(R.id.tvPageContent)).setText(R.string.help_support_content);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
