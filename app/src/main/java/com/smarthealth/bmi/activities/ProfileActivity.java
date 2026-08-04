package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.User;
import com.smarthealth.bmi.models.UserGoal;
import com.smarthealth.bmi.utils.BottomNavHelper;
import com.smarthealth.bmi.utils.SessionManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private double targetWeight = 100.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        new Thread(() -> {
            int userId = sessionManager.getUserId();
            User user = DatabaseClient.getInstance(this).getAppDatabase().userDao().getById(userId);
            UserGoal goal = DatabaseClient.getInstance(this).getAppDatabase().userGoalDao().getByUser(userId);
            if (goal != null) {
                targetWeight = goal.targetWeightKg;
            }

            runOnUiThread(() -> {
                if (user != null) {
                    ((TextView) findViewById(R.id.tvProfileName)).setText(user.name);
                }
                updateGoalDisplay();
            });
        }).start();

        Button btnDecrement = findViewById(R.id.btnGoalDecrement);
        Button btnIncrement = findViewById(R.id.btnGoalIncrement);
        TextView tvGoal = findViewById(R.id.tvGoalWeight);

        btnDecrement.setOnClickListener(v -> {
            targetWeight = Math.max(20, targetWeight - 1);
            updateGoalDisplay();
            persistGoal();
        });

        btnIncrement.setOnClickListener(v -> {
            targetWeight = Math.min(300, targetWeight + 1);
            updateGoalDisplay();
            persistGoal();
        });

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, EditProfileActivity.class));
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        findViewById(R.id.btnSettings).setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });

        findViewById(R.id.btnHelpSupport).setOnClickListener(v -> {
            startActivity(new Intent(this, HelpSupportActivity.class));
        });

        findViewById(R.id.btnAbout).setOnClickListener(v -> {
            startActivity(new Intent(this, AboutActivity.class));
        });

        BottomNavigationView navView = findViewById(R.id.bottom_navigation);
        BottomNavHelper.setup(this, navView, R.id.nav_profile);
    }

    private void updateGoalDisplay() {
        int val = (int) targetWeight;
        ((TextView) findViewById(R.id.tvGoalWeight)).setText(String.valueOf(val));
    }

    private void persistGoal() {
        new Thread(() -> {
            int userId = sessionManager.getUserId();
            UserGoal goal = DatabaseClient.getInstance(this).getAppDatabase().userGoalDao().getByUser(userId);
            if (goal == null) {
                goal = new UserGoal();
                goal.userId = userId;
            }
            goal.targetWeightKg = targetWeight;
            DatabaseClient.getInstance(this).getAppDatabase().userGoalDao().insert(goal);
        }).start();
    }
}
