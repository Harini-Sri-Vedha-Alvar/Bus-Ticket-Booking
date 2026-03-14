package com.ticketsystem.model;

import java.util.ArrayList;
import java.util.List;

public class Route {
    private String routeId, source, destination, busId, departureTime, arrivalTime;
    private double basePrice;
    private List<String> stopIds = new ArrayList<>();

    public Route(String routeId, String source, String destination, String busId,
                 String departureTime, String arrivalTime, double basePrice) {
        this.routeId = routeId; this.source = source; this.destination = destination;
        this.busId = busId; this.departureTime = departureTime;
        this.arrivalTime = arrivalTime; this.basePrice = basePrice;
    }

    public String getRouteId()              { return routeId; }
    public String getSource()               { return source; }
    public void setSource(String v)         { source = v; }
    public String getDestination()          { return destination; }
    public void setDestination(String v)    { destination = v; }
    public String getBusId()               { return busId; }
    public void setBusId(String v)         { busId = v; }
    public String getDepartureTime()        { return departureTime; }
    public void setDepartureTime(String v)  { departureTime = v; }
    public String getArrivalTime()          { return arrivalTime; }
    public void setArrivalTime(String v)    { arrivalTime = v; }
    public double getBasePrice()            { return basePrice; }
    public void setBasePrice(double v)      { basePrice = v; }
    public List<String> getStopIds()        { return stopIds; }
    public void setStopIds(List<String> v)  { stopIds = v; }
    public void addStop(String stopId)      { stopIds.add(stopId); }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s | Bus: %s | Dep: %s | Arr: %s | Rs.%.0f",
                routeId, source, destination, busId, departureTime, arrivalTime, basePrice);
    }
}
