package com.smarthealth.bmi.utils;

public class BMICalculator {

    public static double calculateMetric(double weightKg, double heightCm) {
        if (heightCm <= 0) return 0.0;
        double heightM = heightCm / 100.0;
        return weightKg / (heightM * heightM);
    }

    public static double calculateImperial(double weightLbs, double heightInches) {
        if (heightInches <= 0) return 0.0;
        return 703.0 * weightLbs / (heightInches * heightInches);
    }

    public static BMICategory getCategory(double bmi) {
        if (bmi < 18.5) {
            return BMICategory.UNDERWEIGHT;
        } else if (bmi <= 24.9) {
            return BMICategory.HEALTHY;
        } else if (bmi <= 29.9) {
            return BMICategory.OVERWEIGHT;
        } else {
            return BMICategory.OBESE;
        }
    }
}
