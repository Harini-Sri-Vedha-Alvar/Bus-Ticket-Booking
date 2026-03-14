package com.ticketsystem.model;

import java.io.Serializable;

public class Bus implements Serializable {
    private static final long serialVersionUID = 1L;

    private String busId;
    private String busNumber;
    private String busName;
    private String type; // AC, NON-AC, SLEEPER, SEMI-SLEEPER
    private int totalSeats;
    private int availableSeats;
    private String status; // ACTIVE, INACTIVE

    public Bus(String busId, String busNumber, String busName, String type,
               int totalSeats) {
        this.busId = busId;
        this.busNumber = busNumber;
        this.busName = busName;
        this.type = type;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.status = "ACTIVE";
    }

    public String getBusId() { return busId; }
    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }
    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void bookSeat() {
        if (availableSeats > 0) availableSeats--;
    }

    public void cancelSeat() {
        if (availableSeats < totalSeats) availableSeats++;
    }

    @Override
    public String toString() {
        return String.format("Bus[id=%s, number=%s, name=%s, type=%s, seats=%d/%d, status=%s]",
                busId, busNumber, busName, type, availableSeats, totalSeats, status);
    }
}
