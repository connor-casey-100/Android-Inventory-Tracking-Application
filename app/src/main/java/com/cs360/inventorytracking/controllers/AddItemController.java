package com.cs360.inventorytracking.controllers;

import com.cs360.inventorytracking.data.DatabaseHelper;
import com.cs360.inventorytracking.data.InventoryDao;
import com.cs360.inventorytracking.data.InventoryItem;

public class AddItemController {
    private final InventoryDao inventoryDao;

    public AddItemController(DatabaseHelper dbHelper) {

        this.inventoryDao = new InventoryDao(dbHelper);
    }

    // Validates inputs, handles parsing, and requests database inserts.
    // Returns a string message indicating success or error.
    public String validateAndSaveItem(String itemName, String quantityString) {
        // Input validation
        if (itemName.isEmpty() || quantityString.isEmpty()) {
            return "Please enter all fields";
        }

        try {
            // Data Preparation
            int quantity = Integer.parseInt(quantityString);

            // Interaction with db Helper
            boolean isInserted = inventoryDao.addInventoryItem(itemName, quantity);

            return isInserted ? "SUCCESS" : "Error saving item to database";

        } catch (NumberFormatException e) {
            return "Quantity must be a valid number";
        }
    }
}
