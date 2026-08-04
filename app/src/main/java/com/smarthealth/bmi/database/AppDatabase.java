package com.smarthealth.bmi.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.smarthealth.bmi.models.HealthLog;
import com.smarthealth.bmi.models.User;
import com.smarthealth.bmi.models.UserGoal;

@Database(entities = {User.class, HealthLog.class, UserGoal.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract HealthLogDao healthLogDao();
    public abstract UserGoalDao userGoalDao();
}
