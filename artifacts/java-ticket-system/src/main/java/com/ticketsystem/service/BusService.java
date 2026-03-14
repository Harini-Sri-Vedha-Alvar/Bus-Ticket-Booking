package com.ticketsystem.service;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.Bus;
import com.ticketsystem.model.Route;
import com.ticketsystem.model.Stop;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusService {

    private final DatabaseManager db;

    public BusService(DatabaseManager db) {
        this.db = db;
    }

    // ==================== BUSES ====================
    public Bus addBus(String busNumber, String busName, String type, int totalSeats) {
        String id = db.nextId("bus", "B");
        String sql = "INSERT INTO buses VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, busNumber); ps.setString(3, busName);
            ps.setString(4, type); ps.setInt(5, totalSeats); ps.setInt(6, totalSeats);
            ps.setString(7, "ACTIVE");
            ps.executeUpdate();
            return new Bus(id, busNumber, busName, type, totalSeats, totalSeats, "ACTIVE");
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean updateBus(String busId, String busNumber, String busName,
                             String type, int totalSeats) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("UPDATE buses SET ");
        if (busNumber != null && !busNumber.isEmpty()) { sql.append("bus_number=?,"); params.add(busNumber); }
        if (busName != null && !busName.isEmpty())     { sql.append("bus_name=?,");   params.add(busName); }
        if (type != null && !type.isEmpty())           { sql.append("type=?,");       params.add(type); }
        if (totalSeats > 0)                            { sql.append("total_seats=?,"); params.add(totalSeats); }
        if (params.isEmpty()) return false;
        sql.deleteCharAt(sql.length() - 1);
        sql.append(" WHERE bus_id=?");
        params.add(busId);
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean toggleBusStatus(String busId) {
        String sql = "UPDATE buses SET status = CASE WHEN status='ACTIVE' THEN 'INACTIVE' ELSE 'ACTIVE' END WHERE bus_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, busId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean removeBus(String busId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM buses WHERE bus_id=?")) {
            ps.setString(1, busId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public Bus getBusById(String id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM buses WHERE bus_id=?")) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBus(rs);
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return null;
    }

    public List<Bus> getAllBuses() {
        List<Bus> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM buses ORDER BY bus_id")) {
            while (rs.next()) list.add(mapBus(rs));
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    private Bus mapBus(ResultSet rs) throws SQLException {
        return new Bus(rs.getString("bus_id"), rs.getString("bus_number"), rs.getString("bus_name"),
                rs.getString("type"), rs.getInt("total_seats"),
                rs.getInt("available_seats"), rs.getString("status"));
    }

    // ==================== ROUTES ====================
    public Route addRoute(String source, String destination, String busId,
                          String depTime, String arrTime, double price) {
        String id = db.nextId("route", "R");
        String sql = "INSERT INTO routes VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, source); ps.setString(3, destination);
            ps.setString(4, busId); ps.setString(5, depTime); ps.setString(6, arrTime);
            ps.setDouble(7, price);
            ps.executeUpdate();
            return new Route(id, source, destination, busId, depTime, arrTime, price);
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean addStopToRoute(String routeId, String stopId) {
        String orderSql = "SELECT COALESCE(MAX(stop_order),0)+1 FROM route_stops WHERE route_id=?";
        String sql = "INSERT IGNORE INTO route_stops VALUES (?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement psOrder = conn.prepareStatement(orderSql);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            psOrder.setString(1, routeId);
            ResultSet rs = psOrder.executeQuery();
            int nextOrder = rs.next() ? rs.getInt(1) : 1;
            ps.setString(1, routeId); ps.setString(2, stopId); ps.setInt(3, nextOrder);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean updateRoute(String routeId, String source, String dest, String busId,
                               String depTime, String arrTime, double price) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("UPDATE routes SET ");
        if (source != null && !source.isEmpty())  { sql.append("source=?,");         params.add(source); }
        if (dest != null && !dest.isEmpty())       { sql.append("destination=?,");    params.add(dest); }
        if (busId != null && !busId.isEmpty())     { sql.append("bus_id=?,");         params.add(busId); }
        if (depTime != null && !depTime.isEmpty()) { sql.append("departure_time=?,"); params.add(depTime); }
        if (arrTime != null && !arrTime.isEmpty()) { sql.append("arrival_time=?,");   params.add(arrTime); }
        if (price > 0)                             { sql.append("base_price=?,");     params.add(price); }
        if (params.isEmpty()) return false;
        sql.deleteCharAt(sql.length() - 1);
        sql.append(" WHERE route_id=?");
        params.add(routeId);
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean removeRoute(String routeId) {
        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM route_stops WHERE route_id=?")) {
                ps.setString(1, routeId); ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM routes WHERE route_id=?")) {
                ps.setString(1, routeId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public Route getRouteById(String id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM routes WHERE route_id=?")) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Route r = mapRoute(rs);
                loadRouteStops(conn, r);
                return r;
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return null;
    }

    public List<Route> getAllRoutes() {
        List<Route> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM routes ORDER BY route_id")) {
            while (rs.next()) {
                Route r = mapRoute(rs);
                loadRouteStops(conn, r);
                list.add(r);
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    public List<Route> searchRoutes(String source, String destination) {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM routes WHERE LOWER(source)=LOWER(?) AND LOWER(destination)=LOWER(?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, source); ps.setString(2, destination);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Route r = mapRoute(rs);
                loadRouteStops(conn, r);
                list.add(r);
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    private void loadRouteStops(Connection conn, Route route) throws SQLException {
        String sql = "SELECT stop_id FROM route_stops WHERE route_id=? ORDER BY stop_order";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, route.getRouteId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) route.addStop(rs.getString("stop_id"));
        }
    }

    private Route mapRoute(ResultSet rs) throws SQLException {
        return new Route(rs.getString("route_id"), rs.getString("source"),
                rs.getString("destination"), rs.getString("bus_id"),
                rs.getString("departure_time"), rs.getString("arrival_time"),
                rs.getDouble("base_price"));
    }

    // ==================== STOPS ====================
    public Stop addStop(String stopName, String city, String arrivalTime) {
        String id = db.nextId("stop", "S");
        String sql = "INSERT INTO stops VALUES (?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, stopName);
            ps.setString(3, city); ps.setString(4, arrivalTime);
            ps.executeUpdate();
            return new Stop(id, stopName, city, arrivalTime);
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean updateStop(String stopId, String stopName, String city, String arrivalTime) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("UPDATE stops SET ");
        if (stopName != null && !stopName.isEmpty())     { sql.append("stop_name=?,");    params.add(stopName); }
        if (city != null && !city.isEmpty())              { sql.append("city=?,");          params.add(city); }
        if (arrivalTime != null && !arrivalTime.isEmpty()){ sql.append("arrival_time=?,");  params.add(arrivalTime); }
        if (params.isEmpty()) return false;
        sql.deleteCharAt(sql.length() - 1);
        sql.append(" WHERE stop_id=?");
        params.add(stopId);
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public Stop getStopById(String id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM stops WHERE stop_id=?")) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapStop(rs);
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return null;
    }

    public List<Stop> getAllStops() {
        List<Stop> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM stops ORDER BY stop_id")) {
            while (rs.next()) list.add(mapStop(rs));
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    private Stop mapStop(ResultSet rs) throws SQLException {
        return new Stop(rs.getString("stop_id"), rs.getString("stop_name"),
                rs.getString("city"), rs.getString("arrival_time"));
    }
}
