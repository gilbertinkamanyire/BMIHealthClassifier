package com.smarthealth.bmi.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.MenuItem;

import androidx.annotation.NonNull;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.smarthealth.bmi.R;
import com.smarthealth.bmi.activities.CalculatorActivity;
import com.smarthealth.bmi.activities.LogsActivity;
import com.smarthealth.bmi.activities.ProfileActivity;

public class BottomNavHelper {

    public static void setup(@NonNull Activity activity, @NonNull BottomNavigationView navView, int selectedId) {
        navView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) {
                return true;
            }
            if (id == R.id.nav_calculator) {
                startActivity(activity, CalculatorActivity.class);
            } else if (id == R.id.nav_logs) {
                startActivity(activity, LogsActivity.class);
            } else if (id == R.id.nav_profile) {
                startActivity(activity, ProfileActivity.class);
            }
            return true;
        });
        navView.getMenu().findItem(selectedId).setChecked(true);
    }

    private static void startActivity(Activity activity, Class<?> target) {
        Intent intent = new Intent(activity, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
    }
}
