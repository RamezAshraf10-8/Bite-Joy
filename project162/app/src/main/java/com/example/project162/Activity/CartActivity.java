package com.example.project162.Activity;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.project162.Adapter.CartAdapter;
import com.example.project162.Helper.ChangeNumberItemsListener;
import com.example.project162.Helper.ManagmentCart;
import com.example.project162.Helper.NotificationHelper;
import com.example.project162.databinding.ActivityCartBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class CartActivity extends BaseActivity {
    private ActivityCartBinding binding;
    private ManagmentCart managmentCart;
    private double tax;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        managmentCart = new ManagmentCart(this);

        setVariable();
        initList();
        calculateCart();
    }

    private void initList() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.cardView.setLayoutManager(linearLayoutManager);

        binding.cardView.setAdapter(new CartAdapter(managmentCart.getListCart(), this, new ChangeNumberItemsListener() {
            @Override
            public void change() {
                calculateCart();
            }
        }));
    }

    private void calculateCart() {
        double percentTax = 0.02;
        double delivery = 10;

        double totalFee = managmentCart.getTotalFee();
        tax = Math.round((totalFee * percentTax) * 100.0) / 100.0;
        double total = Math.round((totalFee + tax + delivery) * 100.0) / 100.0;
        double itemTotal = Math.round(totalFee * 100.0) / 100.0;

        binding.totalFeeTxt.setText("EGP" + itemTotal);
        binding.taxTxt.setText("EGP" + tax);
        binding.deliveryTxt.setText("EGP" + delivery);
        binding.totalTxt.setText("EGP" + total);

        // Check if cart is essentially empty
        if (totalFee == 0 || managmentCart.getListCart().isEmpty()) {
            binding.emptyTxt.setVisibility(View.VISIBLE);
            binding.scrollView4.setVisibility(View.GONE);
        } else {
            binding.emptyTxt.setVisibility(View.GONE);
            binding.scrollView4.setVisibility(View.VISIBLE);
        }
    }

    private void setVariable() {
        binding.backBtn.setOnClickListener(v -> finish());

        // --- DELETE ALL BUTTON LOGIC ---
        // Ensure you have a View with android:id="@+id/deleteBtn" in activity_cart.xml
        binding.deleteBtn.setOnClickListener(v -> {
            if (managmentCart.getListCart().isEmpty()) {
                Toast.makeText(CartActivity.this, "Cart is already empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show Confirmation Dialog
            new AlertDialog.Builder(CartActivity.this)
                    .setTitle("Clear Cart")
                    .setMessage("Are you sure you want to delete all items?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        managmentCart.clearCart();
                        calculateCart();
                        initList(); // Refresh adapter
                        Toast.makeText(CartActivity.this, "Cart Cleared", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        binding.placeOrderBtn.setOnClickListener(v -> {
            // 1. Double Check Cart is not empty
            if (managmentCart.getListCart().isEmpty()) {
                Toast.makeText(CartActivity.this, "Cart is Empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Check Login
            String uid = FirebaseAuth.getInstance().getUid();
            if (uid == null) {
                Toast.makeText(CartActivity.this, "Please Login First", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(CartActivity.this, LoginActivity.class));
                return;
            }

            // 3. Prepare Data
            HashMap<String, Object> orderMap = new HashMap<>();
            orderMap.put("userId", uid);
            orderMap.put("totalPrice", binding.totalTxt.getText().toString());
            orderMap.put("status", "Placed");
            orderMap.put("timestamp", System.currentTimeMillis());

            // 4. Send to Firebase
            String databaseUrl = "https://project162-foodapp-27d2a-default-rtdb.europe-west1.firebasedatabase.app";
            DatabaseReference ordersRef = FirebaseDatabase.getInstance(databaseUrl).getReference("Orders");
            String orderId = ordersRef.push().getKey();

            if (orderId != null) {
                ordersRef.child(orderId).setValue(orderMap).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        managmentCart.clearCart();
                        NotificationHelper.showNotification(CartActivity.this, "Order Placed", "Tracking started!");

                        try {
                            Intent intent = new Intent(CartActivity.this, TrackingOrderActivity.class);
                            intent.putExtra("orderId", orderId);
                            startActivity(intent);
                            finish();
                        } catch (Exception e) {
                            Log.e("CartDebug", "Error opening Tracking: " + e.getMessage());
                            Toast.makeText(CartActivity.this, "Tracking Screen Error (Check Manifest)", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(CartActivity.this, "Database Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}