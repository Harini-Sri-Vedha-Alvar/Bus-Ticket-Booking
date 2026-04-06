package com.ticketsystem.service;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.Payment;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PaymentService {

    private final DatabaseManager db;

    public PaymentService(DatabaseManager db) {
        this.db = db;
    }

    public Payment initiatePayment(String bookingId, String paymentMethod, double amount) {
        String paymentId = db.nextId("payment", "PY");
        String sql = "INSERT INTO payments (payment_id, booking_id, payment_method, amount, status) VALUES (?,?,?,?,?)";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            ps.setString(2, bookingId);
            ps.setString(3, paymentMethod);
            ps.setDouble(4, amount);
            ps.setString(5, "PENDING");
            ps.executeUpdate();

            return new Payment(paymentId, bookingId, paymentMethod, amount, "PENDING", null, null, null, null);
        } catch (SQLException e) {
            throw new RuntimeException("Payment initiation failed: " + e.getMessage(), e);
        }
    }

    public boolean completePayment(String paymentId, String transactionId, String cardNumber, String cardHolderName) {
        String paymentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        String sql = "UPDATE payments SET status='COMPLETED', transaction_id=?, payment_time=?, card_number=?, card_holder_name=? WHERE payment_id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transactionId);
            ps.setString(2, paymentTime);
            ps.setString(3, cardNumber != null ? maskCardNumber(cardNumber) : null);
            ps.setString(4, cardHolderName);
            ps.setString(5, paymentId);
            int updated = ps.executeUpdate();

            if (updated > 0) {
                // Update booking status to CONFIRMED and decrement seats
                Payment payment = getPaymentById(paymentId);
                if (payment != null) {
                    updateBookingStatus(payment.getBookingId(), "CONFIRMED");
                    decrementAvailableSeats(payment.getBookingId());
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Payment completion failed: " + e.getMessage(), e);
        }
    }

    public boolean completeQRPayment(String paymentId, String transactionId) {
        String paymentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        String sql = "UPDATE payments SET status='COMPLETED', transaction_id=?, payment_time=? WHERE payment_id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transactionId);
            ps.setString(2, paymentTime);
            ps.setString(3, paymentId);
            int updated = ps.executeUpdate();

            if (updated > 0) {
                // Update booking status to CONFIRMED and decrement seats
                Payment payment = getPaymentById(paymentId);
                if (payment != null) {
                    updateBookingStatus(payment.getBookingId(), "CONFIRMED");
                    decrementAvailableSeats(payment.getBookingId());
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("QR payment completion failed: " + e.getMessage(), e);
        }
    }

    private void decrementAvailableSeats(String bookingId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE buses SET available_seats = available_seats - 1 WHERE bus_id = (SELECT bus_id FROM bookings WHERE booking_id = ?) AND available_seats > 0")) {
            ps.setString(1, bookingId);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Log error but don't throw - payment is already processed
            System.err.println("Failed to decrement available seats: " + e.getMessage());
        }
    }

    private void updateBookingStatus(String bookingId, String status) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET status=? WHERE booking_id=?")) {
            ps.setString(1, status);
            ps.setString(2, bookingId);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Log error but don't throw - payment is already processed
            System.err.println("Failed to update booking status: " + e.getMessage());
        }
    }

    public Payment getPaymentById(String paymentId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM payments WHERE payment_id=?")) {
            ps.setString(1, paymentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Payment(
                    rs.getString("payment_id"),
                    rs.getString("booking_id"),
                    rs.getString("payment_method"),
                    rs.getDouble("amount"),
                    rs.getString("status"),
                    rs.getString("transaction_id"),
                    rs.getString("payment_time"),
                    rs.getString("card_number"),
                    rs.getString("card_holder_name")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get payment: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Payment> getPaymentsByBookingId(String bookingId) {
        List<Payment> payments = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM payments WHERE booking_id=? ORDER BY payment_time DESC")) {
            ps.setString(1, bookingId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                payments.add(new Payment(
                    rs.getString("payment_id"),
                    rs.getString("booking_id"),
                    rs.getString("payment_method"),
                    rs.getDouble("amount"),
                    rs.getString("status"),
                    rs.getString("transaction_id"),
                    rs.getString("payment_time"),
                    rs.getString("card_number"),
                    rs.getString("card_holder_name")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get payments: " + e.getMessage(), e);
        }
        return payments;
    }

    public String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return cardNumber;
        return cardNumber.substring(0, 4) + "****" + cardNumber.substring(cardNumber.length() - 4);
    }

    public String generateQRCode(String paymentId, double amount) {
        // Simple QR code representation for console
        return String.format("""
            ██████████████████████████████████
            █                                █
            █  PAYMENT QR CODE               █
            █  Payment ID: %s         █
            █  Amount: Rs.%.2f              █
            █                                █
            █  Scan with your payment app    █
            █                                █
            ██████████████████████████████████
            """, paymentId, amount);
    }
}