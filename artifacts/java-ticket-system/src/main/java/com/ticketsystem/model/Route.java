package com.ticketsystem.model;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;

public class Route implements Serializable {
    private static final long serialVersionUID = 1L;

    private String routeId;
    private String source;
    private String destination;
    private String busId;
    private String departureTime;
    private String arrivalTime;
    private double basePrice;
    private List<String> stopIds; // ordered list of stop IDs

    public Route(String routeId, String source, String destination, String busId,
                 String departureTime, String arrivalTime, double basePrice) {
        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.busId = busId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.basePrice = basePrice;
        this.stopIds = new ArrayList<>();
    }

    public String getRouteId() { return routeId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getBusId() { return busId; }
    public void setBusId(String busId) { this.busId = busId; }
    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }
    public List<String> getStopIds() { return stopIds; }
    public void addStop(String stopId) { this.stopIds.add(stopId); }

    @Override
    public String toString() {
        return String.format("Route[id=%s, %s -> %s, bus=%s, dep=%s, arr=%s, price=%.2f]",
                routeId, source, destination, busId, departureTime, arrivalTime, basePrice);
    }
}
