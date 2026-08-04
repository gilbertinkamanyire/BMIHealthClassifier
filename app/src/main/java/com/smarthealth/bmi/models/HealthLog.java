package com.smarthealth.bmi.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "health_logs")
public class HealthLog {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "user_id")
    public int userId;

    @ColumnInfo(name = "date")
    public long date;

    @ColumnInfo(name = "bmi")
    public double bmi;

    @ColumnInfo(name = "weight_kg")
    public double weightKg;

    @ColumnInfo(name = "weight_change_kg")
    public double weightChangeKg;

    @ColumnInfo(name = "height_cm")
    public double heightCm;

    @ColumnInfo(name = "category")
    public String category;

    @ColumnInfo(name = "notes")
    public String notes;
}
