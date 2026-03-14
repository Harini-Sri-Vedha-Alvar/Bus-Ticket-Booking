package com.ticketsystem.model;

import java.util.ArrayList;
import java.util.List;

public class FoodOrder {
    private String orderId, bookingId, vendorId, stopId, status;
    private double totalCost;
    private List<OrderItem> items = new ArrayList<>();

    public FoodOrder(String orderId, String bookingId, String vendorId,
                     String stopId, double totalCost, String status) {
        this.orderId = orderId; this.bookingId = bookingId; this.vendorId = vendorId;
        this.stopId = stopId; this.totalCost = totalCost; this.status = status;
    }

    public String getOrderId()           { return orderId; }
    public String getBookingId()         { return bookingId; }
    public String getVendorId()          { return vendorId; }
    public String getStopId()            { return stopId; }
    public double getTotalCost()         { return totalCost; }
    public void setTotalCost(double v)   { totalCost = v; }
    public String getStatus()            { return status; }
    public void setStatus(String v)      { status = v; }
    public List<OrderItem> getItems()    { return items; }
    public void setItems(List<OrderItem> v) { items = v; }
    public void addItem(OrderItem item)  { items.add(item); totalCost += item.getSubtotal(); }

    public static class OrderItem {
        private String itemId, itemName;
        private int quantity;
        private double unitPrice;

        public OrderItem(String itemId, String itemName, int quantity, double unitPrice) {
            this.itemId = itemId; this.itemName = itemName;
            this.quantity = quantity; this.unitPrice = unitPrice;
        }

        public String getItemId()    { return itemId; }
        public String getItemName()  { return itemName; }
        public int getQuantity()     { return quantity; }
        public double getUnitPrice() { return unitPrice; }
        public double getSubtotal()  { return quantity * unitPrice; }

        @Override
        public String toString() {
            return String.format("    %-26s x%-3d @ Rs.%-8.2f = Rs.%.2f",
                    itemName, quantity, unitPrice, getSubtotal());
        }
    }
}
