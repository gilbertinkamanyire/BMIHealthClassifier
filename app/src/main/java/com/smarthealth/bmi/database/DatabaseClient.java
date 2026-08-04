package com.smarthealth.bmi.database;

import android.content.Context;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.smarthealth.bmi.models.User;

public class DatabaseClient {
    private static AppDatabase appDatabase;
    private static DatabaseClient instance;

    public static synchronized DatabaseClient getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseClient(context);
        }
        return instance;
    }

    private DatabaseClient(Context context) {
        appDatabase = Room.databaseBuilder(context.getApplicationContext(),
                AppDatabase.class, "BMIHealthDB")
                .fallbackToDestructiveMigration()
                .build();

        new Thread(() -> {
            User existing = appDatabase.userDao().getByEmail("damba@example.com");
            if (existing == null) {
                PreSeeder.seedDemoData(appDatabase);
            }
        }).start();
    }

    public AppDatabase getAppDatabase() {
        return appDatabase;
    }
}
