package com.ticketsystem.model;

import java.util.ArrayList;
import java.util.List;

public class FoodVendor {
    private String vendorId, vendorName, stopId, cuisineType;
    private boolean open;
    private List<FoodItem> menu = new ArrayList<>();

    public FoodVendor(String vendorId, String vendorName, String stopId,
                      String cuisineType, boolean open) {
        this.vendorId = vendorId; this.vendorName = vendorName; this.stopId = stopId;
        this.cuisineType = cuisineType; this.open = open;
    }

    public String getVendorId()           { return vendorId; }
    public String getVendorName()         { return vendorName; }
    public void setVendorName(String v)   { vendorName = v; }
    public String getStopId()             { return stopId; }
    public String getCuisineType()        { return cuisineType; }
    public void setCuisineType(String v)  { cuisineType = v; }
    public boolean isOpen()               { return open; }
    public void setOpen(boolean v)        { open = v; }
    public List<FoodItem> getMenu()       { return menu; }
    public void setMenu(List<FoodItem> m) { menu = m; }
    public void addMenuItem(FoodItem item){ menu.add(item); }

    public FoodItem getMenuItemById(String id) {
        return menu.stream().filter(i -> i.getItemId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Stop: %s | %s | Items: %d | %s",
                vendorId, vendorName, stopId, cuisineType, menu.size(), open ? "OPEN" : "CLOSED");
    }
}
