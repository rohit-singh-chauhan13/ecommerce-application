package com.serviceflow.ecommerce.model;

import java.sql.Timestamp;
import java.util.List;

public class OrderPlaced {
    private String orderId;
    private int userId;
    private double totalAmount;
    private String status;
    private Timestamp orderDate;
    private String shippingAddress;
    private List<Items> items;

    
    // Getters & setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public List<Items> getItems() { return items; }
    public void setItems(List<Items> items) { this.items = items; }
}
