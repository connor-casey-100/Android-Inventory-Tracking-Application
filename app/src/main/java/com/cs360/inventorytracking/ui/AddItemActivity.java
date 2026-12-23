package com.cs360.inventorytracking.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cs360.inventorytracking.R;
import com.cs360.inventorytracking.controllers.AddItemController;
import com.cs360.inventorytracking.data.DatabaseHelper;
import com.google.android.material.button.MaterialButton;

public class AddItemActivity extends AppCompatActivity {

    // Declare UI View Variables
    private EditText inputNewItemName;
    private EditText inputInitialQuantity;
    private MaterialButton buttonSaveItem;

    // Declare controller to handle logic
    private AddItemController controller;

    //** Add Item Activity Initialization **//
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_item);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addItem), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database helper and controller
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        controller = new AddItemController(dbHelper);

        // Bind Views to XML IDs
        inputNewItemName = findViewById(R.id.inputNewItemName);
        inputInitialQuantity = findViewById(R.id.inputInitialQuantity);
        buttonSaveItem = findViewById(R.id.buttonSaveItem);

        // Forward input to logic handler
        buttonSaveItem.setOnClickListener(v -> {
            String itemName = inputNewItemName.getText().toString().trim();
            String quantityString = inputInitialQuantity.getText().toString().trim();

            // Ask controller to process the data
            String result = controller.validateAndSaveItem(itemName, quantityString);

            // Update UI based on the response code
            if ("SUCCESS".equals(result)) {
                Toast.makeText(AddItemActivity.this, "Item Added Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(AddItemActivity.this, result, Toast.LENGTH_SHORT).show();
            }
        });

        // Bind view to the back button to go back to main activity
        MaterialButton buttonBack = findViewById(R.id.buttonBack);

        // Set the click listener
        buttonBack.setOnClickListener(v -> {
            finish(); // Closes the activity and returns to main activity
        });
    }
}