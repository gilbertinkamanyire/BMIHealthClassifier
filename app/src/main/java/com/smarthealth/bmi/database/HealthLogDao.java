package com.smarthealth.bmi.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.smarthealth.bmi.models.HealthLog;

import java.util.List;

@Dao
public interface HealthLogDao {
    @Insert
    long insert(HealthLog log);

    @Query("SELECT * FROM health_logs ORDER BY date DESC")
    List<HealthLog> fetchAllDescending();

    @Query("SELECT * FROM health_logs WHERE user_id = :userId ORDER BY date DESC")
    List<HealthLog> getAllByUser(int userId);

    @Query("SELECT * FROM health_logs WHERE user_id = :userId ORDER BY date DESC LIMIT 1")
    HealthLog getLatestByUser(int userId);

    @Query("SELECT * FROM health_logs WHERE id = :logId LIMIT 1")
    HealthLog getById(int logId);
}
