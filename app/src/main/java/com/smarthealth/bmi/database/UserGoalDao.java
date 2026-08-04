package com.smarthealth.bmi.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.smarthealth.bmi.models.UserGoal;

@Dao
public interface UserGoalDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    long insert(UserGoal goal);

    @Query("SELECT * FROM user_goals WHERE user_id = :userId LIMIT 1")
    UserGoal getByUser(int userId);

    @Update
    void update(UserGoal goal);
}
