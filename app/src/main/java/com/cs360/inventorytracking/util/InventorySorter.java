package com.cs360.inventorytracking.util;

import com.cs360.inventorytracking.data.InventoryItem;
import java.util.ArrayList;

public class InventorySorter {
    // Sorts the inventory array list by quantity using Quick Sort.
    public static ArrayList<InventoryItem> sortByQuantity(ArrayList<InventoryItem> list) {
        // Base case - list with 0 or 1 element is already sorted
        if (list == null || list.size() <= 1) {
            return list;
        }

        // Pick pivot element
        int pivotIndex = list.size() / 2;
        InventoryItem pivot = list.get(pivotIndex);

        ArrayList<InventoryItem> left = new ArrayList<>();
        ArrayList<InventoryItem> right = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            if (i == pivotIndex) continue; // Skip the pivot

            InventoryItem current = list.get(i);

            if (current.getQuantity() < pivot.getQuantity()) {
                left.add(current);
            } else if (current.getQuantity() > pivot.getQuantity()) {
                right.add(current);
            }

            // Same quantity - Maintain existing order until one item is greater or smaller in quantity than the other
            else {
                if (i < pivotIndex) {
                    left.add(current);
                } else {
                    right.add(current);
                }
            }
        }

        // Recursively sort left and right partitions
        ArrayList<InventoryItem> sortedLeft = sortByQuantity(left);
        ArrayList<InventoryItem> sortedRight = sortByQuantity(right);

        // Combine sortedLeft + pivot + sortedRight
        ArrayList<InventoryItem> result = new ArrayList<>(sortedLeft);
        result.add(pivot);
        result.addAll(sortedRight);

        return result;
    }

    // Sorts the inventory array list alphabetically by item name using Quick Sort.
    public static ArrayList<InventoryItem> sortAlphabetically(ArrayList<InventoryItem> list) {
        // Base case - list with 0 or 1 element is already sorted
        if (list == null || list.size() <= 1) {
            return list;
        }

        // Pick pivot element
        int pivotIndex = list.size() / 2;
        InventoryItem pivot = list.get(pivotIndex);

        ArrayList<InventoryItem> left = new ArrayList<>();
        ArrayList<InventoryItem> right = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            if (i == pivotIndex) continue; // Skip the pivot

            InventoryItem current = list.get(i);

            // String comparison
            if (current.getName().compareToIgnoreCase(pivot.getName()) < 0) {
                left.add(current);
            } else {
                right.add(current);
            }
        }

        // Recursively sort left and right partitions
        ArrayList<InventoryItem> sortedLeft = sortAlphabetically(left);
        ArrayList<InventoryItem> sortedRight = sortAlphabetically(right);

        // Combine sortedLeft + pivot + sortedRight
        ArrayList<InventoryItem> result = new ArrayList<>(sortedLeft);
        result.add(pivot);
        result.addAll(sortedRight);

        return result;
    }
}
