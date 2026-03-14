package com.ticketsystem.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FoodOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private String orderId;
    private String bookingId;
    private String vendorId;
    private String stopId;
    private List<OrderItem> items;
    private String status; // PENDING, CONFIRMED, DELIVERED, CANCELLED
    private double totalCost;

    public FoodOrder(String orderId, String bookingId, String vendorId, String stopId) {
        this.orderId = orderId;
        this.bookingId = bookingId;
        this.vendorId = vendorId;
        this.stopId = stopId;
        this.items = new ArrayList<>();
        this.status = "CONFIRMED";
        this.totalCost = 0.0;
    }

    public String getOrderId() { return orderId; }
    public String getBookingId() { return bookingId; }
    public String getVendorId() { return vendorId; }
    public String getStopId() { return stopId; }
    public List<OrderItem> getItems() { return items; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void addItem(OrderItem item) {
        items.add(item);
        totalCost += item.getSubtotal();
    }

    public double getTotalCost() { return totalCost; }

    @Override
    public String toString() {
        return String.format("FoodOrder[id=%s, vendor=%s, stop=%s, items=%d, total=Rs.%.2f, status=%s]",
                orderId, vendorId, stopId, items.size(), totalCost, status);
    }

    public static class OrderItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private String itemId;
        private String itemName;
        private int quantity;
        private double unitPrice;

        public OrderItem(String itemId, String itemName, int quantity, double unitPrice) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public String getItemId() { return itemId; }
        public String getItemName() { return itemName; }
        public int getQuantity() { return quantity; }
        public double getUnitPrice() { return unitPrice; }
        public double getSubtotal() { return quantity * unitPrice; }

        @Override
        public String toString() {
            return String.format("  %-25s x%d @ Rs.%.2f = Rs.%.2f", itemName, quantity, unitPrice, getSubtotal());
        }
    }
}
