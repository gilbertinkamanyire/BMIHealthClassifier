package com.smarthealth.bmi.utils;

import com.smarthealth.bmi.R;

public enum BMICategory {
    UNDERWEIGHT(R.string.category_underweight),
    HEALTHY(R.string.category_healthy),
    OVERWEIGHT(R.string.category_overweight),
    OBESE(R.string.category_obese);

    public final int stringResId;

    BMICategory(int stringResId) {
        this.stringResId = stringResId;
    }
}
