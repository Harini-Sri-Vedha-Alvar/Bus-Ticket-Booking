package com.ticketsystem.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FoodVendor implements Serializable {
    private static final long serialVersionUID = 1L;

    private String vendorId;
    private String vendorName;
    private String stopId;
    private String cuisineType;
    private List<FoodItem> menu;
    private boolean isOpen;

    public FoodVendor(String vendorId, String vendorName, String stopId, String cuisineType) {
        this.vendorId = vendorId;
        this.vendorName = vendorName;
        this.stopId = stopId;
        this.cuisineType = cuisineType;
        this.menu = new ArrayList<>();
        this.isOpen = true;
    }

    public String getVendorId() { return vendorId; }
    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }
    public String getStopId() { return stopId; }
    public String getCuisineType() { return cuisineType; }
    public void setCuisineType(String cuisineType) { this.cuisineType = cuisineType; }
    public List<FoodItem> getMenu() { return menu; }
    public void addMenuItem(FoodItem item) { this.menu.add(item); }
    public boolean isOpen() { return isOpen; }
    public void setOpen(boolean open) { isOpen = open; }

    public FoodItem getMenuItemById(String itemId) {
        return menu.stream()
                .filter(item -> item.getItemId().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public String toString() {
        return String.format("Vendor[id=%s, name=%s, stop=%s, cuisine=%s, items=%d, open=%s]",
                vendorId, vendorName, stopId, cuisineType, menu.size(), isOpen);
    }
}
