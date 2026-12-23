package com.cs360.inventorytracking.controllers;

import android.content.Context;
import android.content.SharedPreferences;

public class SmsSettingsController {
    private final SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "InventoryPrefs";
    private static final String KEY_PHONE = "phoneNumber";
    private static final String KEY_SMS_ENABLED = "smsEnabled";

    public static class SmsSettingsState {
        public final boolean isEnabled;
        public final String phoneNumber;

        public SmsSettingsState(boolean isEnabled, String phoneNumber) {
            this.isEnabled = isEnabled;
            this.phoneNumber = phoneNumber;
        }
    }

    public SmsSettingsController(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public SmsSettingsState loadSettings() {
        boolean isEnabled = sharedPreferences.getBoolean(KEY_SMS_ENABLED, false);
        String phone = sharedPreferences.getString(KEY_PHONE, "");
        return new SmsSettingsState(isEnabled, phone);
    }

    // Validate phone structure
    public String validateAndEnableSms(String phone) {
        if (phone.isEmpty()) {
            return "Please enter a phone number first";
        }
        if (phone.length() != 10) {
            return "Please enter your 10-digit phone number";
        }

        // Input is valid, but Activity has to confirm system permission
        return "VALID_INPUT";
    }

    // Saves settings parameters directly to SharedPreferences
    public void saveSettings(String phone, boolean isEnabled) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PHONE, phone);
        editor.putBoolean(KEY_SMS_ENABLED, isEnabled);
        editor.apply();
    }
}
