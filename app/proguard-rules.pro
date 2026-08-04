# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified in
# the Android Gradle plugin. For more details, see:
# https://developer.android.com/studio/build/shrink-code

# Keep Room entities
-keep class com.smarthealth.bmi.models.** { *; }
