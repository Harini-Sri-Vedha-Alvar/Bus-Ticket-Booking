package com.ticketsystem.model;

import java.util.ArrayList;
import java.util.List;

public class Booking {
    private String bookingId, userId, routeId, busId, travelDate, status, bookingTime;
    private int seatNumber;
    private double ticketPrice;
    private List<FoodOrder> foodOrders = new ArrayList<>();

    public Booking(String bookingId, String userId, String routeId, String busId,
                   int seatNumber, String travelDate, double ticketPrice,
                   String status, String bookingTime) {
        this.bookingId = bookingId; this.userId = userId; this.routeId = routeId;
        this.busId = busId; this.seatNumber = seatNumber; this.travelDate = travelDate;
        this.ticketPrice = ticketPrice; this.status = status; this.bookingTime = bookingTime;
    }

    public String getBookingId()            { return bookingId; }
    public String getUserId()               { return userId; }
    public String getRouteId()              { return routeId; }
    public String getBusId()               { return busId; }
    public int getSeatNumber()             { return seatNumber; }
    public String getTravelDate()          { return travelDate; }
    public double getTicketPrice()         { return ticketPrice; }
    public String getStatus()              { return status; }
    public void setStatus(String v)        { status = v; }
    public String getBookingTime()         { return bookingTime; }
    public List<FoodOrder> getFoodOrders() { return foodOrders; }
    public void setFoodOrders(List<FoodOrder> v) { foodOrders = v; }
    public void addFoodOrder(FoodOrder o)  { foodOrders.add(o); }

    public double getTotalFoodCost() {
        return foodOrders.stream().mapToDouble(FoodOrder::getTotalCost).sum();
    }

    public double getGrandTotal() { return ticketPrice + getTotalFoodCost(); }

    @Override
    public String toString() {
        return String.format("[%s] User:%s Route:%s Seat:%d Date:%s Rs.%.0f %s",
                bookingId, userId, routeId, seatNumber, travelDate, ticketPrice, status);
    }
}
