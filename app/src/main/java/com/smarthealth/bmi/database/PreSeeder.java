package com.smarthealth.bmi.database;

import android.content.Context;

import com.smarthealth.bmi.models.HealthLog;
import com.smarthealth.bmi.models.User;
import com.smarthealth.bmi.models.UserGoal;

public class PreSeeder {

    public static void seedDemoData(AppDatabase db) {
        new Thread(() -> {
            User existing = db.userDao().getByEmail("damba@example.com");
            if (existing != null) return;

            User user = new User();
            user.name = "Damba James";
            user.gender = "Male";
            user.age = 28;
            user.email = "damba@example.com";
            user.password = "password123";
            user.securityQuestion = "What is your favorite color?";
            user.securityAnswer = "blue";
            user.securityQuestion2 = "What is your pet's name?";
            user.securityAnswer2 = "buddy";
            user.securityQuestion3 = "What city were you born in?";
            user.securityAnswer3 = "london";
            long userId = db.userDao().insert(user);

            UserGoal goal = new UserGoal();
            goal.userId = (int) userId;
            goal.targetWeightKg = 70.0;
            db.userGoalDao().insert(goal);

            long now = System.currentTimeMillis();
            HealthLog log1 = new HealthLog();
            log1.userId = (int) userId;
            log1.date = now - 7 * 24 * 60 * 60 * 1000;
            log1.bmi = 21.8;
            log1.weightKg = 68.0;
            log1.weightChangeKg = -1.0;
            log1.heightCm = 175.0;
            log1.category = "HEALTHY";
            log1.notes = "Feeling great this week";
            db.healthLogDao().insert(log1);

            HealthLog log2 = new HealthLog();
            log2.userId = (int) userId;
            log2.date = now;
            log2.bmi = 22.1;
            log2.weightKg = 69.0;
            log2.weightChangeKg = 1.0;
            log2.heightCm = 175.0;
            log2.category = "HEALTHY";
            log2.notes = "Consistent progress";
            db.healthLogDao().insert(log2);
        }).start();
    }
}
