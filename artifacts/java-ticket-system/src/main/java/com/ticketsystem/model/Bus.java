package com.ticketsystem.model;

public class Bus {
    private String busId, busNumber, busName, type, status;
    private int totalSeats, availableSeats;

    public Bus(String busId, String busNumber, String busName, String type,
               int totalSeats, int availableSeats, String status) {
        this.busId = busId; this.busNumber = busNumber; this.busName = busName;
        this.type = type; this.totalSeats = totalSeats;
        this.availableSeats = availableSeats; this.status = status;
    }

    public String getBusId()           { return busId; }
    public String getBusNumber()       { return busNumber; }
    public void setBusNumber(String v) { busNumber = v; }
    public String getBusName()         { return busName; }
    public void setBusName(String v)   { busName = v; }
    public String getType()            { return type; }
    public void setType(String v)      { type = v; }
    public int getTotalSeats()         { return totalSeats; }
    public void setTotalSeats(int v)   { totalSeats = v; }
    public int getAvailableSeats()     { return availableSeats; }
    public void setAvailableSeats(int v){ availableSeats = v; }
    public String getStatus()          { return status; }
    public void setStatus(String v)    { status = v; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | Seats: %d/%d | %s",
                busId, busNumber, busName, type, availableSeats, totalSeats, status);
    }
}
