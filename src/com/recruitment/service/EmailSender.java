
package com.recruitment.service;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailSender {

    public static void sendEmail(
            String to,
            String subject,
            String messageText) throws Exception {

        String username = System.getenv("GMAIL_USERNAME");
        String password = System.getenv("GMAIL_APP_PASSWORD");

        if (username == null || password == null) {
            throw new Exception(
                "Gmail credentials not found in PowerShell!"
            );
        }

        Properties properties = new Properties();

        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(
            properties,
            new Authenticator() {
                protected PasswordAuthentication
                getPasswordAuthentication() {
                    return new PasswordAuthentication(
                        username, password
                    );
                }
            }
        );

        Message email = new MimeMessage(session);

        email.setFrom(new InternetAddress(username));
        email.setRecipients(
            Message.RecipientType.TO,
            InternetAddress.parse(to)
        );

        email.setSubject(subject);
        email.setText(messageText);

        Transport.send(email);

        System.out.println("Email sent successfully!");
    }

    public static void main(String[] args) {

        try {
            String username = System.getenv("GMAIL_USERNAME");

            if (username == null || username.isBlank()) {
                System.out.println("Gmail username not configured!");
                return;
            }

            // Send test email to your own Gmail account
            sendEmail(
                username,
                "Recruitment Automation - Test Email",
                "Hello!\n\n"
                + "This is a test email from our "
                + "Java Recruitment Automation System.\n\n"
                + "Gmail SMTP integration is working!\n\n"
                + "Regards,\nRecruitment Automation"
            );

        } catch (Exception e) {
            System.out.println("Email sending failed!");
            System.out.println("Error: " + e.getMessage());
        }
    }
}
			