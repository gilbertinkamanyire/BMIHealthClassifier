package com.smarthealth.bmi.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.smarthealth.bmi.models.HealthLog;
import com.smarthealth.bmi.models.User;
import com.smarthealth.bmi.models.UserGoal;

import java.util.List;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getById(int userId);

    @Update
    void update(User user);
}
