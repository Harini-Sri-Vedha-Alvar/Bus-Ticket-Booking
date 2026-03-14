package com.ticketsystem.model;

public class Stop {
    private String stopId, stopName, city, arrivalTime;

    public Stop(String stopId, String stopName, String city, String arrivalTime) {
        this.stopId = stopId; this.stopName = stopName; this.city = city; this.arrivalTime = arrivalTime;
    }

    public String getStopId()              { return stopId; }
    public String getStopName()            { return stopName; }
    public void setStopName(String v)      { stopName = v; }
    public String getCity()               { return city; }
    public void setCity(String v)         { city = v; }
    public String getArrivalTime()         { return arrivalTime; }
    public void setArrivalTime(String v)   { arrivalTime = v; }

    @Override
    public String toString() {
        return String.format("[%s] %s, %s (Est: %s)", stopId, stopName, city, arrivalTime);
    }
}
