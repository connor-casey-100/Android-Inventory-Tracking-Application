package com.cs360.inventorytracking.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;

import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cs360.inventorytracking.R;
import com.cs360.inventorytracking.data.InventoryDao;
import com.cs360.inventorytracking.data.InventoryItem;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {

    // Define listener for quantity changing
    public interface OnQuantityChangeListener {
        void onQuantityChanged();
    }

    private Context context;
    private ArrayList<InventoryItem> inventoryList;
    private InventoryDao inventoryDao;
    private OnQuantityChangeListener quantityChangeListener;

    //** Constructor **//
    public InventoryAdapter(Context context, ArrayList<InventoryItem> inventoryList, InventoryDao inventoryDao, OnQuantityChangeListener listener) {
        this.context = context;
        this.inventoryList = inventoryList;
        this.inventoryDao = inventoryDao;
        this.quantityChangeListener = listener;
    }

    //** Create View Holder **//
    // Inflates the item_inventory.xml layout for each tile
    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_inventory, parent, false);
        return new InventoryViewHolder(view);
    }

    //** Bind Data to View **//
    // Connects the specific data to the specific tile UI elements
    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        InventoryItem currentItem = inventoryList.get(position);

        holder.textItemName.setText(currentItem.getName());
        holder.textQuantity.setText(String.valueOf(currentItem.getQuantity()));

        // Update Logic for Increase Button
        holder.buttonIncrease.setOnClickListener(v -> {
            int newQty = currentItem.getQuantity() + 1;
            inventoryDao.updateQuantity(currentItem.getId(), newQty); // Update DB
            currentItem.setQuantity(newQty); // Update Local list
            if (quantityChangeListener != null) {
                quantityChangeListener.onQuantityChanged(); // Refresh and Re-sort
            }
        });

        // Update logic for Decrease Button
        holder.buttonDecrease.setOnClickListener(v -> {
            int oldQty = currentItem.getQuantity();
            int newQty = oldQty - 1;

            if (newQty < 0) {
                newQty = 0; // Prevent negative stock
            } else {
                inventoryDao.updateQuantity(currentItem.getId(), newQty);
                currentItem.setQuantity(newQty);
                if (quantityChangeListener != null) {
                    quantityChangeListener.onQuantityChanged(); // Refresh and Re-sort
                }

                // Check if the item just hit 0
                if (newQty == 0) {
                    // Retrieve the SharedPreferences to see if the user allows or denies SMS
                    SharedPreferences prefs = context.getSharedPreferences("InventoryPrefs", Context.MODE_PRIVATE);
                    boolean isSmsEnabled = prefs.getBoolean("smsEnabled", false);
                    String phoneNum = prefs.getString("phoneNumber", "");

                    // If disabled, the app ignores this block and continues functioning as normal
                    if (isSmsEnabled && !phoneNum.isEmpty()) {

                        // Verify Android system permission wasn't revoked
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                            try {
                                // Initialize the SMS Manager
                                SmsManager smsManager = SmsManager.getDefault();
                                String message = "Inventory Alert: " + currentItem.getName() + " is out of stock.";

                                Toast.makeText(context, "SMS Sent: " + message, Toast.LENGTH_LONG).show();
                            } catch (Exception e) {
                                Toast.makeText(context, "SMS Failed to send", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
            }
        });

        // Delete logic for delete button
        holder.buttonDelete.setOnClickListener(v -> {
            inventoryDao.deleteItem(currentItem.getId()); // Remove from DB
            inventoryList.remove(position); // Remove from Local list
            notifyItemRemoved(position); // Remove from grid
            notifyItemRangeChanged(position, inventoryList.size()); // Fix index shifting
        });
    }

    //** Get Item Count **//
    @Override
    public int getItemCount() {
        return inventoryList.size();
    }

    //** View Holder Class **//
    // Caches the UI elements to save memory while scrolling
    public static class InventoryViewHolder extends RecyclerView.ViewHolder {
        TextView textItemName, textQuantity;
        Button buttonIncrease, buttonDecrease;
        MaterialButton buttonDelete;

        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textItemName = itemView.findViewById(R.id.textItemName);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            buttonIncrease = itemView.findViewById(R.id.buttonIncrease);
            buttonDecrease = itemView.findViewById(R.id.buttonDecrease);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
