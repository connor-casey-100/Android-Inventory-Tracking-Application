package com.cs360.inventorytracking.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Base64;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class UserDao {

    private final DatabaseHelper dbHelper;

    public UserDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    //** Cryptographic Security Helpers **//
    // Generates a cryptographically secure 16-byte random salt encoded as Base64
    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[]salt = new byte[16];
        random.nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    // Hashes password + salt combination using SHA-256
    private String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Combine password bytes with salt bytes
            digest.update(Base64.decode(salt, Base64.NO_WRAP));
            byte[] hashBytes = digest.digest(password.getBytes());
            return Base64.encodeToString(hashBytes, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    //** Create New Login **//
    // Stores the username, hash, and salt in SQLite
    public boolean addUser(String username, String password) {
        // Open the db in write mode to insert data
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Generate a unique salt
        String salt = generateSalt();

        // Hash the password with the unique salt
        String hashedPassword = hashPassword(password, salt);

        if (hashedPassword == null) {
            return false;
        }

        // Store username, hash, and salt in SQLite
        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseHelper.COL_USERNAME, username.trim().toLowerCase());
        contentValues.put(DatabaseHelper.COL_PASSWORD_HASH, hashedPassword);
        contentValues.put(DatabaseHelper.COL_PASSWORD_SALT, salt);

        // insert() attempts to write data. Returns -1 if there is an error
        long result = db.insert(DatabaseHelper.TABLE_USERS, null, contentValues);
        return result != -1;
    }

    //** Check Username and Password **//
    // Queries the database for the user's stored salt and password hash and compare with the password attempt
    public boolean checkUser(String username, String passwordAttempt) {
        // Open db in read-only mode to save memory
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Query the table for the user's stored salt and password hash
        String[] columns = {DatabaseHelper.COL_PASSWORD_HASH, DatabaseHelper.COL_PASSWORD_SALT};
        String selection = DatabaseHelper.COL_USERNAME + "=?";
        String[] selectionArgs = {username.trim().toLowerCase()};

        // Cursor acts as a pointer to the result returned by the query
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);

        boolean isAuthenticated = false;

        // Check if cursor finds a row with a matching username
        if (cursor.moveToFirst()) {
            int hashIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PASSWORD_HASH);
            int saltIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PASSWORD_SALT);

            String storedHash = cursor.getString(hashIndex);
            String storedSalt = cursor.getString(saltIndex);

            // Hash the incoming password attempt using the retrieved salt
            String testHash = hashPassword(passwordAttempt, storedSalt);

            // Compare the test hash against the stored hash
            isAuthenticated = storedHash != null && storedHash.equals(testHash);

        }

        // Close cursor to prevent memory leaks
        cursor.close();

        return isAuthenticated;
    }
}
