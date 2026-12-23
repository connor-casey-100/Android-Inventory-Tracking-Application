package com.cs360.inventorytracking.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class InventoryDao {

    private final DatabaseHelper dbHelper;

    public InventoryDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    //** CREATE: Add Item **//
    public boolean addInventoryItem(String itemName, int quantity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        // Bind data to the values
        contentValues.put(DatabaseHelper.COL_ITEM_NAME, itemName);
        contentValues.put(DatabaseHelper.COL_ITEM_QTY, quantity);

        long result = db.insert(DatabaseHelper.TABLE_INVENTORY, null, contentValues);
        return result != -1;
    }

    //** READ: Get All Items **//
    public Cursor getInventory() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Returns Cursor to all rows in the inventory table
        return db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_INVENTORY, null);
    }

    //** UPDATE: Change Item Quantity **//
    public void updateQuantity(int itemId, int newQuantity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseHelper.COL_ITEM_QTY, newQuantity);

        // Updates the row where the item id matches the one passed
        db.update(DatabaseHelper.TABLE_INVENTORY, contentValues, DatabaseHelper.COL_ITEM_ID + "=?", new String[]{String.valueOf(itemId)});
    }

    //** DELETE: Remove Item **//
    public void deleteItem(int itemId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Deletes the row matching the specific item id
        db.delete(DatabaseHelper.TABLE_INVENTORY, DatabaseHelper.COL_ITEM_ID + "=?", new String[]{String.valueOf(itemId)});
    }
}
