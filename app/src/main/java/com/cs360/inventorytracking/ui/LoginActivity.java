package com.cs360.inventorytracking.ui;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cs360.inventorytracking.R;
import com.cs360.inventorytracking.controllers.LoginController;
import com.cs360.inventorytracking.data.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    // Declare UI View Variables
    private EditText inputUsername;
    private EditText inputPassword;
    private Button buttonLogin;
    private Button buttonCreateAccount;

    // Declare controller for business logic
    private LoginController controller;

    //** Login Activity Initialize **//
    // Called when the screen is first created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Adjust UI padding so elements don't hide under the phone's system status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginScreen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DB helper and controller
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        controller = new LoginController(dbHelper);

        // Bind the Java variables to XML IDs
        inputUsername = findViewById(R.id.inputUsername);
        inputPassword = findViewById(R.id.inputPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);

        //** Login Button Click Handler **//
        // Click listener for login button
        buttonLogin.setOnClickListener(v -> {
            // Get the text from the EditText fields and trim whitespace
            String user = inputUsername.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();

            // Pass to controller
            String result = controller.handleLogin(user, password);

            if ("SUCCESS".equals(result)) {
                Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, result, Toast.LENGTH_SHORT).show();
            }
        });

        //** Create Account Button Click Handler **//
        // Click listener for create account button
        buttonCreateAccount.setOnClickListener(v -> {
            // Get the text from the EditText fields and trim whitespace
            String user = inputUsername.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();

            // Pass to controller
            String result = controller.handleCreateAccount(user, password);

            if ("ACCOUNT_CREATED".equals(result)) {
                Toast.makeText(LoginActivity.this, "Account created. You can now login", Toast.LENGTH_LONG).show();
                inputUsername.setText("");
                inputPassword.setText("");
            } else {
                Toast.makeText(LoginActivity.this, result, Toast.LENGTH_SHORT).show();
            }
        });
    }
}