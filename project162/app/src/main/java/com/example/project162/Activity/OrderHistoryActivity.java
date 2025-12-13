package com.example.project162.Activity;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.DatePickerDialog; // Import for Date Picker
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.project162.Adapter.OrderAdapter;
import com.example.project162.Domain.Order;
import com.example.project162.databinding.ActivityOrderHistoryBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class OrderHistoryActivity extends BaseActivity {
    private ActivityOrderHistoryBinding binding;
    private OrderAdapter orderAdapter;
    private ArrayList<Order> orderList;

    // Default filter dates (e.g., show all orders)
    private long startTimeFilter = 0; // Epoch start time
    private long endTimeFilter = Long.MAX_VALUE; // Maximum long value

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.backBtn.setOnClickListener(v -> finish());

        // --- ADD THIS BLOCK TO FIX THE FILTER BUTTON ---
        binding.filterDateBtn.setOnClickListener(v -> {
            // Log to confirm the button is working
            Log.d("FilterDebug", "Filter button clicked. Opening Date Picker.");
            showDateRangePicker();
        });
        // ------------------------------------------------

        loadOrderHistory();
    }

    // --- Method to show Date Picker ---
    private void showDateRangePicker() {
        final Calendar calendar = Calendar.getInstance();

        // 1. Pick Start Date
        DatePickerDialog startDatePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth, 0, 0, 0);
            startTimeFilter = calendar.getTimeInMillis();

            // 2. Pick End Date after Start Date is selected
            DatePickerDialog endDatePicker = new DatePickerDialog(this, (view2, year2, month2, dayOfMonth2) -> {
                calendar.set(year2, month2, dayOfMonth2, 23, 59, 59); // Set to end of day
                endTimeFilter = calendar.getTimeInMillis();

                // 3. Reload data with new filters
                loadOrderHistory();

                // Optional: Show selected range
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
                String dateRange = sdf.format(new Date(startTimeFilter)) + " - " + sdf.format(new Date(endTimeFilter));
                Toast.makeText(this, "Filtering: " + dateRange, Toast.LENGTH_LONG).show();

            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

            endDatePicker.setTitle("Select End Date");
            endDatePicker.show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        startDatePicker.setTitle("Select Start Date");
        startDatePicker.show();
    }


    private void loadOrderHistory() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            binding.emptyHistoryTxt.setText("Please log in to view history.");
            binding.emptyHistoryTxt.setVisibility(View.VISIBLE);
            return;
        }

        orderList = new ArrayList<>();
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("Orders");

        // Query to filter by userId (we filter timestamp locally)
        Query userOrdersQuery = ordersRef
                .orderByChild("userId")
                .equalTo(uid);

        userOrdersQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<Order> filteredList = new ArrayList<>();

                if (snapshot.exists()) {
                    for (DataSnapshot issue : snapshot.getChildren()) {
                        Order order = issue.getValue(Order.class);
                        if (order != null) {
                            // Local filter by timestamp range
                            if (order.getTimestamp() >= startTimeFilter && order.getTimestamp() <= endTimeFilter) {
                                order.setOrderId(issue.getKey());
                                filteredList.add(order);
                            }
                        }
                    }

                    orderList.clear();
                    orderList.addAll(filteredList);

                    if (orderList.isEmpty()) {
                        String message = (startTimeFilter == 0 && endTimeFilter == Long.MAX_VALUE)
                                ? "No past orders found."
                                : "No orders found in the selected date range.";
                        binding.emptyHistoryTxt.setText(message);
                        binding.emptyHistoryTxt.setVisibility(View.VISIBLE);
                        binding.ordersRecyclerView.setVisibility(View.GONE);
                    } else {
                        setupRecyclerView();
                        binding.emptyHistoryTxt.setVisibility(View.GONE);
                        binding.ordersRecyclerView.setVisibility(View.VISIBLE);
                    }
                } else {
                    binding.emptyHistoryTxt.setText("No past orders found.");
                    binding.emptyHistoryTxt.setVisibility(View.VISIBLE);
                    binding.ordersRecyclerView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("OrderHistory", "Firebase Error: " + error.getMessage());
                Toast.makeText(OrderHistoryActivity.this, "Failed to load history.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupRecyclerView() {
        binding.ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        Collections.reverse(orderList);

        orderAdapter = new OrderAdapter(orderList);
        binding.ordersRecyclerView.setAdapter(orderAdapter);
    }
}