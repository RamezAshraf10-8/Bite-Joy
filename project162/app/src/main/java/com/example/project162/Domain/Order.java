package com.example.project162.Domain;

// Note: This class must be public and have an empty constructor for Firebase Realtime Database
// to automatically convert the database snapshot (JSON) into a Java object.
public class Order {
    // Public fields are often used for simpler Firebase POJOs (Plain Old Java Objects)
    public String orderId;
    public String userId;
    public String totalPrice;
    public String status;
    public Long timestamp;

    public Order() {
        // Empty constructor required for Firebase deserialization
    }

    public Order(String orderId, String userId, String totalPrice, String status, Long timestamp) {
        this.orderId = orderId;
        this.userId = userId;
        this.totalPrice = totalPrice;
        this.status = status;
        this.timestamp = timestamp;
    }

    // --- Getters and Setters (Required for filtering logic in OrderHistoryActivity) ---

    public String getOrderId() {
        return orderId;
    }

    // Setter needed to populate the ID field after fetching data, as Firebase stores the ID as the parent key.
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public String getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public Long getTimestamp() {
        // Handles case where timestamp might be null (though it shouldn't be if saved correctly)
        return timestamp != null ? timestamp : 0L;
    }

    // Firebase requires setters for private fields, but since we used public fields, we only need the setter for orderId (the key).
}