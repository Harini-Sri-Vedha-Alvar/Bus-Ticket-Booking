package com.ticketsystem.service;

import java.util.HashMap;
import java.util.Map;

/**
 * OTP Service for handling One-Time Password (OTP) generation and delivery.
 * 
 * This service can be extended to integrate with:
 * - Email Service (JavaMail, SendGrid, AWS SES, etc.)
 * - SMS Service (Twilio, AWS SNS, Nexmo, etc.)
 */
public class OTPService {

    private static final OTPService instance = new OTPService();
    private final Map<String, OTPRecord> otpStore = new HashMap<>();

    private OTPService() {}

    public static OTPService getInstance() {
        return instance;
    }

    public String generateOTP() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }

    public void storeOTP(String identifier, String otp, long expiryMillis) {
        otpStore.put(identifier, new OTPRecord(otp, System.currentTimeMillis() + expiryMillis));
    }

    public boolean validateOTP(String identifier, String otp) {
        OTPRecord record = otpStore.get(identifier);
        if (record == null) return false;
        if (System.currentTimeMillis() > record.expirationTime) {
            otpStore.remove(identifier);
            return false;
        }
        return record.otp.equals(otp);
    }

    public void removeOTP(String identifier) {
        otpStore.remove(identifier);
    }

    // ===================== EMAIL OTP DELIVERY =====================
    /**
     * Send OTP via Email
     * Integration Required: JavaMail, SendGrid, or AWS SES
     * 
     * Example using JavaMail:
     * - Add dependency: javax.mail:javax.mail-api:1.6.2
     * - Implement email sending logic with SMTP configuration
     */
    public boolean sendOTPByEmail(String emailAddress, String otp) {
        // TODO: Integrate with email service
        // Example implementation:
        // EmailClient client = new EmailClient(smtpHost, smtpPort, senderEmail, password);
        // String subject = "Bus Ticket System - OTP Verification";
        // String body = String.format("Your OTP is: %s\nValid for 5 minutes.", otp);
        // return client.sendEmail(emailAddress, subject, body);

        System.out.println("[EMAIL SERVICE NOT CONFIGURED]");
        System.out.println("To: " + emailAddress);
        System.out.println("Subject: Bus Ticket System - OTP Verification");
        System.out.println("Message: Your OTP is: " + otp);
        return true; // Mock success for demo
    }

    // ===================== SMS OTP DELIVERY =====================
    /**
     * Send OTP via SMS
     * Integration Required: Twilio, AWS SNS, or Nexmo
     * 
     * Example using Twilio:
     * - Add dependency: com.twilio.sdk:twilio:8.0.0
     * - Implement SMS sending with Twilio API credentials
     */
    public boolean sendOTPBySMS(String phoneNumber, String otp) {
        // TODO: Integrate with SMS service
        // Example implementation using Twilio:
        // Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        // Message message = Message.creator(
        //     new PhoneNumber("+1234567890"),  // From number
        //     new PhoneNumber(phoneNumber),     // To number
        //     "Your OTP is: " + otp + ". Valid for 5 minutes."
        // ).create();

        System.out.println("[SMS SERVICE NOT CONFIGURED]");
        System.out.println("To: " + phoneNumber);
        System.out.println("Message: Your OTP is: " + otp);
        return true; // Mock success for demo
    }

    // ===================== WHATSAPP OTP DELIVERY =====================
    /**
     * Send OTP via WhatsApp
     * Integration Required: Twilio WhatsApp API or other providers
     */
    public boolean sendOTPByWhatsApp(String phoneNumber, String otp) {
        // TODO: Integrate with WhatsApp API
        System.out.println("[WHATSAPP SERVICE NOT CONFIGURED]");
        System.out.println("To: " + phoneNumber);
        System.out.println("Message: Your OTP is: " + otp);
        return true;
    }

    // ===================== CONFIGURATION HELPERS =====================
    /**
     * Send OTP through multiple channels
     */
    public boolean sendOTPMultiChannel(String email, String phone, String otp) {
        boolean emailSent = sendOTPByEmail(email, otp);
        boolean smsSent = sendOTPBySMS(phone, otp);
        return emailSent || smsSent;
    }

    /**
     * OTP Record - Internal class to track OTP and expiration
     */
    private static class OTPRecord {
        String otp;
        long expirationTime;

        OTPRecord(String otp, long expirationTime) {
            this.otp = otp;
            this.expirationTime = expirationTime;
        }
    }

    /**
     * SETUP GUIDE FOR INTEGRATION
     * 
     * ========== EMAIL INTEGRATION ==========
     * 
     * Option 1: Using JavaMail with SMTP
     * 1. Add dependency to pom.xml:
     *    <dependency>
     *        <groupId>javax.mail</groupId>
     *        <artifactId>javax.mail-api</artifactId>
     *        <version>1.6.2</version>
     *    </dependency>
     *    <dependency>
     *        <groupId>com.sun.mail</groupId>
     *        <artifactId>javax.mail</artifactId>
     *        <version>1.6.2</version>
     *    </dependency>
     * 
     * 2. Create email.properties with SMTP config:
     *    mail.smtp.host=smtp.gmail.com
     *    mail.smtp.port=587
     *    mail.smtp.auth=true
     *    mail.smtp.starttls.enable=true
     *    sender.email=your-email@gmail.com
     *    sender.password=your-app-password
     * 
     * 3. Implement sendOTPByEmail() method
     * 
     * Option 2: Using SendGrid API
     * 1. Sign up at sendgrid.com
     * 2. Add dependency:
     *    <dependency>
     *        <groupId>com.sendgrid</groupId>
     *        <artifactId>sendgrid-java</artifactId>
     *        <version>4.8.0</version>
     *    </dependency>
     * 3. Use SendGrid API key
     * 
     * ========== SMS INTEGRATION ==========
     * 
     * Option 1: Using Twilio
     * 1. Sign up at twilio.com
     * 2. Add dependency:
     *    <dependency>
     *        <groupId>com.twilio.sdk</groupId>
     *        <artifactId>twilio</artifactId>
     *        <version>8.0.0</version>
     *    </dependency>
     * 3. Configure ACCOUNT_SID and AUTH_TOKEN
     * 4. Implement sendOTPBySMS() method
     * 
     * Option 2: Using AWS SNS
     * 1. Set up AWS account and SNS service
     * 2. Add AWS SDK dependency:
     *    <dependency>
     *        <groupId>software.amazon.awssdk</groupId>
     *        <artifactId>sns</artifactId>
     *        <version>2.20.0</version>
     *    </dependency>
     * 
     * Option 3: Using Nexmo/Vonage
     * 1. Sign up at vonage.com
     * 2. Add dependency:
     *    <dependency>
     *        <groupId>com.vonage</groupId>
     *        <artifactId>client-sdk-java</artifactId>
     *        <version>7.4.0</version>
     *    </dependency>
     * 
     * ========== TESTING WITHOUT INTEGRATION ==========
     * In development, OTPs are displayed in console (see MainMenu.java)
     * In production, implement actual service integration above
     */
}
