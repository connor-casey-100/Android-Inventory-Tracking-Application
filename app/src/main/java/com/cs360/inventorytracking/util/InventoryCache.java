package com.cs360.inventorytracking.util;

import com.cs360.inventorytracking.data.InventoryItem;
import java.util.ArrayList;
import java.util.HashMap;

public class InventoryCache {

    // Key: Item Name (String), Value: InventoryItem Object
    private final HashMap<String, InventoryItem> itemMap;

    public InventoryCache() {
        this.itemMap = new HashMap<>();
    }

    // Loads/refreshes cache from the current database list.
    public void loadCache(ArrayList<InventoryItem> inventoryList) {
        itemMap.clear(); // Wipe stale cache entries
        for (InventoryItem item : inventoryList) {
            // Store using lower-case key to make search case-insensitive
            itemMap.put(item.getName().toLowerCase().trim(), item);
        }
    }

    // Constant time lookup - O(1)
    public InventoryItem quickSearch(String searchName) {
        if (searchName == null || searchName.trim().isEmpty()) {
            return null;
        }
        return itemMap.get(searchName.toLowerCase().trim());
    }
}
