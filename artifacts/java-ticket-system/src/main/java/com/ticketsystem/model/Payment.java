package com.ticketsystem.model;

public class Payment {
    private String paymentId;
    private String bookingId;
    private String paymentMethod; // "QR", "CREDIT_CARD", "DEBIT_CARD"
    private double amount;
    private String status; // "PENDING", "COMPLETED", "FAILED"
    private String transactionId;
    private String paymentTime;
    private String cardNumber; // Masked for display
    private String cardHolderName;

    public Payment(String paymentId, String bookingId, String paymentMethod,
                   double amount, String status, String transactionId,
                   String paymentTime, String cardNumber, String cardHolderName) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.status = status;
        this.transactionId = transactionId;
        this.paymentTime = paymentTime;
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
    }

    // Getters
    public String getPaymentId() { return paymentId; }
    public String getBookingId() { return bookingId; }
    public String getPaymentMethod() { return paymentMethod; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public void setStatus(String s) { status = s; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String t) { transactionId = t; }
    public String getPaymentTime() { return paymentTime; }
    public String getCardNumber() { return cardNumber; }
    public String getCardHolderName() { return cardHolderName; }

    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        return "****-****-****-" + cardNumber.substring(cardNumber.length() - 4);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - Rs.%.2f (%s) - %s",
                paymentId, paymentMethod, amount, status, paymentTime);
    }
}