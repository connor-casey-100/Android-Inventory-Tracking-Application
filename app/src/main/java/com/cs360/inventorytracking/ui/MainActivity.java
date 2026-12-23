package com.cs360.inventorytracking.ui;

import android.database.Cursor;
import android.os.Bundle;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;

import com.cs360.inventorytracking.R;
import com.cs360.inventorytracking.data.DatabaseHelper;
import com.cs360.inventorytracking.data.InventoryDao;
import com.cs360.inventorytracking.data.InventoryItem;
import com.cs360.inventorytracking.util.InventoryCache;
import com.cs360.inventorytracking.util.InventorySorter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private InventoryDao inventoryDao;
    private RecyclerView recyclerView;
    private InventoryAdapter adapter;
    private ArrayList<InventoryItem> inventoryList;

    private FloatingActionButton fabAddItem;
    private MaterialButton buttonSettings;
    private MaterialButtonToggleGroup toggleSorting;
    private SearchView searchViewInventory;

    // State tracker for active sort mode
    private boolean isSortByQuantity = true;

    private InventoryCache inventoryCache;

    //** Main Activity Initialization **//
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Use the Main Activity Layout
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboardScreen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database, DAO, list, and cache
        dbHelper = new DatabaseHelper(this);
        inventoryDao = new InventoryDao(dbHelper);
        inventoryList = new ArrayList<>();
        inventoryCache = new InventoryCache();

        // Bind Views
        recyclerView = findViewById(R.id.recyclerViewInventory);
        fabAddItem = findViewById(R.id.fabAddItem);
        buttonSettings = findViewById(R.id.buttonSettings);
        toggleSorting = findViewById(R.id.toggleSorting);
        searchViewInventory = findViewById(R.id.searchViewInventory);

        searchViewInventory.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performCacheSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Enforce a 24 character cap
                if (newText.length() > 24) {
                    String truncated = newText.substring(0, 24);
                    searchViewInventory.setQuery(truncated, false);
                    return true;
                }

                if (newText.trim().isEmpty()) {
                    loadDatabaseData(); // If search is cleared, reload full list
                } else {
                    performCacheSearch(newText);
                }
                return true;
            }
        });

        //** READ logic: Setup Grid
        // Put RecyclerView into a 2-column grid
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new InventoryAdapter(this, inventoryList, inventoryDao, this::applySortAndRefresh);
        recyclerView.setAdapter(adapter);

        // Listener for QuickSort
        toggleSorting.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.buttonSortQty) {
                    isSortByQuantity = true;
                } else if (checkedId == R.id.buttonSortName) {
                    isSortByQuantity = false;
                }
                applySortAndRefresh();
            }
        });

        // Populate the grid from the database
        loadDatabaseData();

        //** Add Item Navigation **//
        fabAddItem.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddItemActivity.class);
            startActivity(intent);
        });

        //** Settings Navigation **//
        buttonSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SmsSettingsActivity.class);
            startActivity(intent);
        });
    }

    //** Load Data **//
    // Refreshes the UI with the latest database records
    @Override
    protected void onResume() {
        super.onResume();
        loadDatabaseData(); // Reloads data when returning from AddItemActivity
    }

    //** Read Database **//
    // Queries the model and translates the SQL Cursor into Java Objects
    private void loadDatabaseData() {
        inventoryList.clear(); // Clear old data to prevent duplicates
        Cursor cursor = inventoryDao.getInventory();

        if (cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                // Extract data from the Cursor columns
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                int qty = cursor.getInt(2);

                // Add to list
                inventoryList.add(new InventoryItem(id, name, qty));
            }
        }
        cursor.close();

        // Populate/Update the HashMap Caching Layer
        inventoryCache.loadCache(inventoryList);

        // Apply QuickSort sorting by quantity and update UI
        applySortAndRefresh();
    }

    // Executes custom QuickSort algorithm based on current selection
    private void applySortAndRefresh() {
        if (inventoryList.isEmpty()) {
            adapter.notifyDataSetChanged();
            return;
        }

        ArrayList<InventoryItem> sortedList;
        if (isSortByQuantity) {
            sortedList = InventorySorter.sortByQuantity(new ArrayList<>(inventoryList));
        } else {
            sortedList = InventorySorter.sortAlphabetically(new ArrayList<>(inventoryList));
        }

        inventoryList.clear();
        inventoryList.addAll(sortedList);
        adapter.notifyDataSetChanged();
    }

    // Helper method for search queries
    private void performCacheSearch(String query) {
        // Utilize O(1) HashMap lookup
        InventoryItem matchedItem = inventoryCache.quickSearch(query);

        inventoryList.clear();
        if (matchedItem != null) {
            inventoryList.add(matchedItem);
        }

        // Redraw grid displaying the matched item
        adapter.notifyDataSetChanged();
    }
}