# OTP Integration Guide for Bus Ticket Booking System

## Current Implementation (Demo Mode)

In the current **console-based application**, OTPs are displayed directly in the console during registration for testing purposes. This allows you to:

1. See the generated OTP immediately
2. Copy and paste it for verification
3. Test the registration flow without external services

### How It Works Currently

```
Registration Flow:
  1. User provides username, password, email, phone
  2. System generates 6-digit OTP
  3. OTP is DISPLAYED IN CONSOLE (Demo Purpose)
  4. User enters OTP to complete registration
  5. Account is verified and activated
```

---

## Production Integration Guide

For a **production system**, you need to send OTPs to actual email/SMS. Follow the steps below:

### Option 1: Email OTP via Gmail (SMTP)

#### Step 1: Set up Gmail App Password
1. Go to https://myaccount.google.com/apppasswords
2. Select "Mail" and "Windows"
3. Generate app password
4. Copy the password

#### Step 2: Create email configuration file
Create `src/main/resources/email.properties`:
```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
sender.email=your-email@gmail.com
sender.password=your-generated-app-password
```

#### Step 3: Add Maven dependency
Add to `pom.xml` in `<dependencies>`:
```xml
<dependency>
    <groupId>javax.mail</groupId>
    <artifactId>javax.mail-api</artifactId>
    <version>1.6.2</version>
</dependency>
<dependency>
    <groupId>com.sun.mail</groupId>
    <artifactId>javax.mail</artifactId>
    <version>1.6.2</version>
</dependency>
```

#### Step 4: Implement EmailService
Create `src/main/java/com/ticketsystem/service/EmailService.java`:

```java
package com.ticketsystem.service;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailService {
    private String senderEmail;
    private String senderPassword;
    private String smtpHost;
    private int smtpPort;

    public EmailService(String host, int port, String email, String password) {
        this.smtpHost = host;
        this.smtpPort = port;
        this.senderEmail = email;
        this.senderPassword = password;
    }

    public boolean sendOTP(String recipientEmail, String otp) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Bus Ticket System - OTP Verification");
            
            String body = "<html><body>" +
                    "<h2>OTP Verification</h2>" +
                    "<p>Your One-Time Password (OTP) is: <b>" + otp + "</b></p>" +
                    "<p>Valid for 5 minutes. Do not share with anyone.</p>" +
                    "</body></html>";
            
            message.setContent(body, "text/html");
            Transport.send(message);
            
            return true;
        } catch (MessagingException e) {
            System.err.println("Failed to send OTP email: " + e.getMessage());
            return false;
        }
    }
}
```

---

### Option 2: SMS OTP via Twilio

#### Step 1: Create Twilio Account
1. Sign up at https://www.twilio.com/try-twilio
2. Get your Account SID and Auth Token
3. Get a Twilio phone number

#### Step 2: Add Maven dependency
Add to `pom.xml`:
```xml
<dependency>
    <groupId>com.twilio.sdk</groupId>
    <artifactId>twilio</artifactId>
    <version>8.0.0</version>
</dependency>
```

#### Step 3: Create SMS configuration
Create `src/main/resources/sms.properties`:
```properties
twilio.account.sid=your-account-sid
twilio.auth.token=your-auth-token
twilio.phone.number=+1-your-twilio-number
```

#### Step 4: Implement SMSService
Create `src/main/java/com/ticketsystem/service/SMSService.java`:

```java
package com.ticketsystem.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class SMSService {
    private String accountSID;
    private String authToken;
    private String fromPhoneNumber;

    public SMSService(String sid, String token, String phoneNumber) {
        this.accountSID = sid;
        this.authToken = token;
        this.fromPhoneNumber = phoneNumber;
    }

    public boolean sendOTP(String recipientPhoneNumber, String otp) {
        try {
            Twilio.init(accountSID, authToken);
            Message message = Message.creator(
                    new PhoneNumber(fromPhoneNumber),     // From number
                    new PhoneNumber(recipientPhoneNumber), // To number
                    "Your Bus Ticket System OTP is: " + otp + ". Valid for 5 minutes."
            ).create();
            
            System.out.println("SMS sent with SID: " + message.getSid());
            return true;
        } catch (Exception e) {
            System.err.println("Failed to send OTP SMS: " + e.getMessage());
            return false;
        }
    }
}
```

---

### Option 3: Multi-Channel (Email + SMS)

For better user experience, send OTP via both channels:

```java
public boolean sendOTPMultiChannel(String email, String phone, String otp) {
    EmailService emailService = new EmailService(...);
    SMSService smsService = new SMSService(...);
    
    boolean emailSent = emailService.sendOTP(email, otp);
    boolean smsSent = smsService.sendOTP(phone, otp);
    
    return emailSent || smsSent; // Success if at least one succeeds
}
```

---

## File Locations for Configuration

After adding service implementations, update:

1. **UserService.java** - Call the actual service instead of displaying in console
```java
// In register() method
OTPService.getInstance().sendOTPMultiChannel(email, phone, otp);
```

2. **Update MainMenu.java** - Remove console display in production
```java
// Comment out or conditionally show OTP display
// printInfo("OTP: " + user.getOtp()); // Remove in production
```

---

## Testing the Implementation

### For Development/Demo (Current):
```bash
mvn package
java -jar target/bus-ticket-system-1.0.0.jar
# OTP will appear in console
```

### For Production (After Integration):
1. Update `email.properties` / `sms.properties` with real credentials
2. Uncomment service calls in UserService
3. Remove console OTP display
4. Rebuild and deploy

---

## Environment Variables (Better Practice)

Instead of hardcoding credentials, use environment variables:

```bash
# Set environment variables
set GMAIL_PASSWORD=your-app-password
set TWILIO_ACCOUNT_SID=your-sid
set TWILIO_AUTH_TOKEN=your-token

# Or in application.properties
gmail.password=${GMAIL_PASSWORD}
twilio.account.sid=${TWILIO_ACCOUNT_SID}
```

---

## Summary

| Mode | OTP Delivery | Use Case |
|------|--------------|----------|
| **Demo** (Current) | Console Display | Development & Testing |
| **Email** | Gmail SMTP | Production Email Delivery |
| **SMS** | Twilio | Production SMS Delivery |
| **Multi-Channel** | Email + SMS | Best User Experience |

Start with the current demo mode for testing, then migrate to email/SMS for production! 🚀
