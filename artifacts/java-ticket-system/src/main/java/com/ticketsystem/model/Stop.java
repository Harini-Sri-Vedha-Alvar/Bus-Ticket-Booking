package com.ticketsystem.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Stop implements Serializable {
    private static final long serialVersionUID = 1L;

    private String stopId;
    private String stopName;
    private String city;
    private String arrivalTime; // scheduled arrival time from source
    private List<String> vendorIds; // food vendors at this stop

    public Stop(String stopId, String stopName, String city, String arrivalTime) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.city = city;
        this.arrivalTime = arrivalTime;
        this.vendorIds = new ArrayList<>();
    }

    public String getStopId() { return stopId; }
    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }
    public List<String> getVendorIds() { return vendorIds; }
    public void addVendor(String vendorId) { this.vendorIds.add(vendorId); }
    public void removeVendor(String vendorId) { this.vendorIds.remove(vendorId); }

    @Override
    public String toString() {
        return String.format("Stop[id=%s, name=%s, city=%s, arrival=%s, vendors=%d]",
                stopId, stopName, city, arrivalTime, vendorIds.size());
    }
}
