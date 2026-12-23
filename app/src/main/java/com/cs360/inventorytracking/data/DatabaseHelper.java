package com.cs360.inventorytracking.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    //** Database and Table constants **//
    private static final String DATABASE_NAME = "Inventory.db";
    private static final int DATABASE_VERSION = 2; // Triggering onUpgrade for authentication addition

    // User Table Constants
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD_HASH = "password_hash";
    public static final String COL_PASSWORD_SALT = "password_salt";

    // Inventory Table Constants
    public static final String TABLE_INVENTORY = "inventory";
    public static final String COL_ITEM_ID = "item_id";
    public static final String COL_ITEM_NAME = "item_name";
    public static final String COL_ITEM_QTY = "quantity";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //** Create Database **//
    // Called the first time the app tries to access the database
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create the users table with a SQL string.
        // Use UNIQUE for the username to prevent duplicate accounts.
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD_HASH + " TEXT NOT NULL, " +
                COL_PASSWORD_SALT + " TEXT NOT NULL)";

        // Execute the raw SQL string
        db.execSQL(createUsersTable);

        // Create the inventory table with a SQL string.
        String createInventoryTable = "CREATE TABLE " + TABLE_INVENTORY + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_NAME + " TEXT NOT NULL, " +
                COL_ITEM_QTY + " INTEGER DEFAULT 0 CHECK (" + COL_ITEM_QTY + " >= 0))";

        // Execute the raw SQL string
        db.execSQL(createInventoryTable);
    }

    //** Upgrade Database **//
    // Called if the DATABASE_VERSION number is increased
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if they exist, then recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVENTORY);
        onCreate(db);
    }
}
