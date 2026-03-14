package com.ticketsystem.service;

import com.ticketsystem.data.DataStore;
import com.ticketsystem.model.Bus;
import com.ticketsystem.model.Route;
import com.ticketsystem.model.Stop;
import com.ticketsystem.util.IdGenerator;

import java.util.Collection;
import java.util.List;

public class BusService {
    private final DataStore dataStore;

    public BusService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    // ---- BUS MANAGEMENT ----
    public Bus addBus(String busNumber, String busName, String type, int totalSeats) {
        Bus bus = new Bus(IdGenerator.nextBusId(), busNumber, busName, type, totalSeats);
        dataStore.addBus(bus);
        return bus;
    }

    public boolean updateBus(String busId, String busNumber, String busName,
                             String type, int totalSeats) {
        Bus bus = dataStore.getBusById(busId);
        if (bus == null) return false;
        if (busNumber != null && !busNumber.isEmpty()) bus.setBusNumber(busNumber);
        if (busName != null && !busName.isEmpty()) bus.setBusName(busName);
        if (type != null && !type.isEmpty()) bus.setType(type);
        if (totalSeats > 0) bus.setTotalSeats(totalSeats);
        dataStore.updateBus(bus);
        return true;
    }

    public boolean toggleBusStatus(String busId) {
        Bus bus = dataStore.getBusById(busId);
        if (bus == null) return false;
        bus.setStatus(bus.getStatus().equals("ACTIVE") ? "INACTIVE" : "ACTIVE");
        dataStore.updateBus(bus);
        return true;
    }

    public boolean removeBus(String busId) {
        if (dataStore.getBusById(busId) == null) return false;
        dataStore.removeBus(busId);
        return true;
    }

    public Bus getBusById(String id) { return dataStore.getBusById(id); }
    public Collection<Bus> getAllBuses() { return dataStore.getAllBuses(); }

    // ---- ROUTE MANAGEMENT ----
    public Route addRoute(String source, String destination, String busId,
                          String depTime, String arrTime, double price) {
        Route route = new Route(IdGenerator.nextRouteId(), source, destination,
                busId, depTime, arrTime, price);
        dataStore.addRoute(route);
        return route;
    }

    public boolean addStopToRoute(String routeId, String stopId) {
        Route route = dataStore.getRouteById(routeId);
        if (route == null) return false;
        route.addStop(stopId);
        dataStore.updateRoute(route);
        return true;
    }

    public boolean updateRoute(String routeId, String source, String dest, String busId,
                               String depTime, String arrTime, double price) {
        Route route = dataStore.getRouteById(routeId);
        if (route == null) return false;
        if (source != null && !source.isEmpty()) route.setSource(source);
        if (dest != null && !dest.isEmpty()) route.setDestination(dest);
        if (busId != null && !busId.isEmpty()) route.setBusId(busId);
        if (depTime != null && !depTime.isEmpty()) route.setDepartureTime(depTime);
        if (arrTime != null && !arrTime.isEmpty()) route.setArrivalTime(arrTime);
        if (price > 0) route.setBasePrice(price);
        dataStore.updateRoute(route);
        return true;
    }

    public boolean removeRoute(String routeId) {
        if (dataStore.getRouteById(routeId) == null) return false;
        dataStore.removeRoute(routeId);
        return true;
    }

    public Route getRouteById(String id) { return dataStore.getRouteById(id); }
    public Collection<Route> getAllRoutes() { return dataStore.getAllRoutes(); }

    public List<Route> searchRoutes(String source, String destination) {
        return dataStore.searchRoutes(source, destination);
    }

    // ---- STOP MANAGEMENT ----
    public Stop addStop(String stopName, String city, String arrivalTime) {
        Stop stop = new Stop(IdGenerator.nextStopId(), stopName, city, arrivalTime);
        dataStore.addStop(stop);
        return stop;
    }

    public boolean updateStop(String stopId, String stopName, String city, String arrivalTime) {
        Stop stop = dataStore.getStopById(stopId);
        if (stop == null) return false;
        if (stopName != null && !stopName.isEmpty()) stop.setStopName(stopName);
        if (city != null && !city.isEmpty()) stop.setCity(city);
        if (arrivalTime != null && !arrivalTime.isEmpty()) stop.setArrivalTime(arrivalTime);
        dataStore.updateStop(stop);
        return true;
    }

    public Stop getStopById(String id) { return dataStore.getStopById(id); }
    public Collection<Stop> getAllStops() { return dataStore.getAllStops(); }
}
