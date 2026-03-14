package com.ticketsystem.model;

public class FoodItem {
    private String itemId, vendorId, itemName, description, category;
    private double price;
    private boolean available;

    public FoodItem(String itemId, String vendorId, String itemName, String description,
                    double price, String category, boolean available) {
        this.itemId = itemId; this.vendorId = vendorId; this.itemName = itemName;
        this.description = description; this.price = price; this.category = category;
        this.available = available;
    }

    public String getItemId()             { return itemId; }
    public String getVendorId()           { return vendorId; }
    public String getItemName()           { return itemName; }
    public void setItemName(String v)     { itemName = v; }
    public String getDescription()        { return description; }
    public void setDescription(String v)  { description = v; }
    public double getPrice()              { return price; }
    public void setPrice(double v)        { price = v; }
    public String getCategory()           { return category; }
    public void setCategory(String v)     { category = v; }
    public boolean isAvailable()          { return available; }
    public void setAvailable(boolean v)   { available = v; }

    @Override
    public String toString() {
        return String.format("  [%-6s] %-26s %-12s Rs.%-8.2f %s",
                itemId, itemName, category, price, available ? "Available" : "Unavailable");
    }
}
