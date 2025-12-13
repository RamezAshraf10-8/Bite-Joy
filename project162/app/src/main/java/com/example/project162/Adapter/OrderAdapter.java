package com.example.project162.Adapter;

import android.content.Context;
import android.content.Intent; // Import for starting new activity
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast; // Import for feedback

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project162.Domain.Order;
import com.example.project162.R;
// Assuming you have an OrderDetailActivity, otherwise you need to create it.
// import com.example.project162.Activity.OrderDetailActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
    private ArrayList<Order> orderList;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    private Context context; // Added Context

    public OrderAdapter(ArrayList<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Set the context here
        this.context = parent.getContext();
        View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_order_history, parent, false);
        return new ViewHolder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.orderIdTxt.setText("Order #" + order.getOrderId().substring(0, 8)); // Shortened ID
        holder.statusTxt.setText(order.getStatus());
        holder.totalPriceTxt.setText(order.getTotalPrice());

        // Convert timestamp to human-readable date
        holder.dateTxt.setText(dateFormat.format(new Date(order.getTimestamp())));

        // Set Status color
        if ("Placed".equals(order.getStatus()) || "Preparing".equals(order.getStatus())) {
            holder.statusTxt.setTextColor(Color.RED);
        } else if ("Delivered".equals(order.getStatus())) {
            holder.statusTxt.setTextColor(Color.parseColor("#4CAF50")); // Green
        } else {
            holder.statusTxt.setTextColor(Color.GRAY);
        }

        // --- NEW: Implement Click Listener ---
        holder.itemView.setOnClickListener(v -> {
            // Replace this Toast with Intent to OrderDetailActivity later
            Toast.makeText(context, "Clicked Order ID: " + order.getOrderId().substring(0, 8), Toast.LENGTH_SHORT).show();

            /* // Example of launching an OrderDetailActivity (Requires creating the activity)
            Intent intent = new Intent(context, OrderDetailActivity.class);
            intent.putExtra("orderId", order.getOrderId());
            context.startActivity(intent);
            */
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // --- NEW METHOD FOR FILTERING ---
    public void setFilteredList(ArrayList<Order> filteredList) {
        this.orderList = filteredList;
        notifyDataSetChanged(); // Tell the RecyclerView to refresh the data
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderIdTxt, dateTxt, statusTxt, totalPriceTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            orderIdTxt = itemView.findViewById(R.id.orderIdTxt);
            dateTxt = itemView.findViewById(R.id.dateTxt);
            statusTxt = itemView.findViewById(R.id.statusTxt);
            totalPriceTxt = itemView.findViewById(R.id.totalPriceTxt);
        }
    }
}