package com.ticketsystem.service;

import com.ticketsystem.data.DataStore;
import com.ticketsystem.model.FoodItem;
import com.ticketsystem.model.FoodVendor;
import com.ticketsystem.model.Stop;
import com.ticketsystem.util.IdGenerator;

import java.util.Collection;
import java.util.List;

public class FoodService {
    private final DataStore dataStore;

    public FoodService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    // ---- VENDOR MANAGEMENT ----
    public FoodVendor addVendor(String vendorName, String stopId, String cuisineType) {
        Stop stop = dataStore.getStopById(stopId);
        if (stop == null) return null;
        FoodVendor vendor = new FoodVendor(IdGenerator.nextVendorId(), vendorName, stopId, cuisineType);
        dataStore.addVendor(vendor);
        stop.addVendor(vendor.getVendorId());
        dataStore.updateStop(stop);
        return vendor;
    }

    public boolean toggleVendorStatus(String vendorId) {
        FoodVendor vendor = dataStore.getVendorById(vendorId);
        if (vendor == null) return false;
        vendor.setOpen(!vendor.isOpen());
        dataStore.updateVendor(vendor);
        return true;
    }

    public boolean updateVendor(String vendorId, String vendorName, String cuisineType) {
        FoodVendor vendor = dataStore.getVendorById(vendorId);
        if (vendor == null) return false;
        if (vendorName != null && !vendorName.isEmpty()) vendor.setVendorName(vendorName);
        if (cuisineType != null && !cuisineType.isEmpty()) vendor.setCuisineType(cuisineType);
        dataStore.updateVendor(vendor);
        return true;
    }

    // ---- MENU MANAGEMENT ----
    public FoodItem addMenuItem(String vendorId, String itemName, String description,
                                double price, String category) {
        FoodVendor vendor = dataStore.getVendorById(vendorId);
        if (vendor == null) return null;
        FoodItem item = new FoodItem(IdGenerator.nextItemId(), itemName, description, price, category);
        vendor.addMenuItem(item);
        dataStore.updateVendor(vendor);
        return item;
    }

    public boolean updateMenuItem(String vendorId, String itemId, String itemName,
                                  String description, double price, String category) {
        FoodVendor vendor = dataStore.getVendorById(vendorId);
        if (vendor == null) return false;
        FoodItem item = vendor.getMenuItemById(itemId);
        if (item == null) return false;
        if (itemName != null && !itemName.isEmpty()) item.setItemName(itemName);
        if (description != null && !description.isEmpty()) item.setDescription(description);
        if (price > 0) item.setPrice(price);
        if (category != null && !category.isEmpty()) item.setCategory(category);
        dataStore.updateVendor(vendor);
        return true;
    }

    public boolean toggleItemAvailability(String vendorId, String itemId) {
        FoodVendor vendor = dataStore.getVendorById(vendorId);
        if (vendor == null) return false;
        FoodItem item = vendor.getMenuItemById(itemId);
        if (item == null) return false;
        item.setAvailable(!item.isAvailable());
        dataStore.updateVendor(vendor);
        return true;
    }

    // ---- QUERIES ----
    public Collection<FoodVendor> getAllVendors() { return dataStore.getAllVendors(); }
    public List<FoodVendor> getVendorsByStop(String stopId) { return dataStore.getVendorsByStop(stopId); }
    public FoodVendor getVendorById(String id) { return dataStore.getVendorById(id); }
}
