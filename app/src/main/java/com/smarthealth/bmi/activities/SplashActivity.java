package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        sessionManager = new SessionManager(this);

        View root = findViewById(R.id.splashRoot);
        root.setOnClickListener(v -> navigateNext());

        findViewById(R.id.btnGetStarted).setOnClickListener(v -> navigateNext());

        new Handler(Looper.getMainLooper()).postDelayed(this::navigateNext, 2500);
    }

    private void navigateNext() {
        if (navigated) return;
        navigated = true;
        Class<?> target = sessionManager.isLoggedIn()
                ? CalculatorActivity.class : LoginActivity.class;
        startActivity(new Intent(SplashActivity.this, target));
        finish();
    }
}
