package com.ticketsystem.model;

import java.io.Serializable;

public class FoodItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String itemId;
    private String itemName;
    private String description;
    private double price;
    private String category; // VEG, NON-VEG, BEVERAGE, SNACK
    private boolean available;

    public FoodItem(String itemId, String itemName, String description,
                    double price, String category) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.description = description;
        this.price = price;
        this.category = category;
        this.available = true;
    }

    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("  [%s] %-25s | %-10s | Rs.%-8.2f | %s",
                itemId, itemName, category, price, available ? "Available" : "Unavailable");
    }
}
