package com.smarthealth.bmi.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "gender")
    public String gender;

    @ColumnInfo(name = "age")
    public int age;

    @ColumnInfo(name = "height_cm")
    public double heightCm;

    @ColumnInfo(name = "date_of_birth")
    public long dateOfBirth;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "password")
    public String password;

    @ColumnInfo(name = "security_question")
    public String securityQuestion;

    @ColumnInfo(name = "security_answer")
    public String securityAnswer;

    @ColumnInfo(name = "security_question_2")
    public String securityQuestion2;

    @ColumnInfo(name = "security_answer_2")
    public String securityAnswer2;

    @ColumnInfo(name = "security_question_3")
    public String securityQuestion3;

    @ColumnInfo(name = "security_answer_3")
    public String securityAnswer3;
}
