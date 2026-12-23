package com.cs360.inventorytracking.controllers;

import com.cs360.inventorytracking.data.DatabaseHelper;
import com.cs360.inventorytracking.data.UserDao;

public class LoginController {
    private final UserDao userDao;

    public LoginController(DatabaseHelper dbHelper) {

        this.userDao = new UserDao(dbHelper);
    }

    // Validates fields and checks user credentials against the database
    public String handleLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            return "Please enter all fields";
        }

        boolean isValid = userDao.checkUser(username, password);
        return isValid ? "SUCCESS" : "Invalid Credentials";
    }

    // Validate fields and register a new database account.
    public String handleCreateAccount(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            return "Please enter all fields";
        }

        boolean isInserted = userDao.addUser(username, password);
        return isInserted ? "ACCOUNT_CREATED" : "Username exists. Try another.";
    }
}
