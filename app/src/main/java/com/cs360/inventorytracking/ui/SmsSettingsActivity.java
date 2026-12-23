package com.cs360.inventorytracking.ui;

import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Button;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cs360.inventorytracking.R;
import com.cs360.inventorytracking.controllers.SmsSettingsController;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SmsSettingsActivity extends AppCompatActivity {

    // Define a unique permission request code
    private static final int SMS_PERMISSION_CODE = 100;

    // View Variables
    private EditText inputPhoneNumber;
    private SwitchMaterial switchEnableSMS;
    private TextView textPermissionStatus;
    private Button buttonFixPermission;

    // Declare controller for business logic
    private SmsSettingsController controller;

    //** SMS Settings Activity Initialization **//
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sms_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.switchEnableSMS), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind views
        inputPhoneNumber = findViewById(R.id.inputPhoneNumber);
        switchEnableSMS = findViewById(R.id.switchEnableSMS);
        textPermissionStatus = findViewById(R.id.textPermissionStatus);
        buttonFixPermission = findViewById(R.id.buttonFixPermission);
        MaterialButton buttonBack = findViewById(R.id.buttonBack);

        // Initialize controller
        controller = new SmsSettingsController(this);

        // Load settings memory
        SmsSettingsController.SmsSettingsState savedState = controller.loadSettings();

        inputPhoneNumber.setText(savedState.phoneNumber);
        switchEnableSMS.setChecked(savedState.isEnabled);

        // Sync the warnings based on settings state
        updateUiState(savedState.isEnabled, savedState.phoneNumber);

        //** Toggle Switch Listener **//
        switchEnableSMS.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                String phone = inputPhoneNumber.getText().toString().trim();
                String checkResult = controller.validateAndEnableSms(phone);

                if (!"VALID_INPUT".equals(checkResult)) {
                    Toast.makeText(this, checkResult, Toast.LENGTH_SHORT).show();
                    switchEnableSMS.setChecked(false); // Switch back off
                    return;
                }

                // Check system permission status
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                    controller.saveSettings(phone, true);
                    updateUiState(true, phone);
                } else {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
                }
            } else {
                controller.saveSettings("", false);
                updateUiState(false, "");
                Toast.makeText(this, "SMS Messages Disabled", Toast.LENGTH_SHORT).show();
            }
        });

        // Set the click listener
        buttonBack.setOnClickListener(v -> {
            finish(); // Closes the activity and returns to main activity
        });

        // Fix Permission Button Click listener
        // Opens the Android System Settings page specifically for this app
        buttonFixPermission.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            Uri uri = Uri.fromParts("package", getPackageName(), null);
            intent.setData(uri);
            startActivity(intent);
        });
    }

    //** Handle Permission Result **//
    // This is triggered after the user clicks "Allow" or "Deny" on the SMS permission request
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            String phone = inputPhoneNumber.getText().toString().trim();
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // User clicked Allow
                controller.saveSettings(phone, true);
                updateUiState(true, phone);
                Toast.makeText(this, "SMS Alerts Enabled", Toast.LENGTH_SHORT).show();
            } else {
                // User clicked Deny
                switchEnableSMS.setChecked(false); // Force switch off
                controller.saveSettings("", false);
                updateUiState(false, phone);
            }
        }
    }

    // Update UI State
    private void updateUiState(boolean isEnabled, String phone) {
        if (!isEnabled && !phone.isEmpty()) {
            textPermissionStatus.setVisibility(View.VISIBLE);
            buttonFixPermission.setVisibility(View.VISIBLE);
        } else {
            textPermissionStatus.setVisibility(View.GONE);
            buttonFixPermission.setVisibility(View.GONE);
        }
    }
}