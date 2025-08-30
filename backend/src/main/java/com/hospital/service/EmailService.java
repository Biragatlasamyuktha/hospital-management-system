package com.hospital.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    public void sendEmail(String recipient, String subject, String message) {
        // For now, we'll just log the email. 
        // In production, you would integrate with actual email service like SendGrid, AWS SES, etc.
        
        logger.info("=== EMAIL NOTIFICATION ===");
        logger.info("To: {}", recipient);
        logger.info("Subject: {}", subject);
        logger.info("Message: {}", message);
        logger.info("========================");
        
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        logger.info("Email sent successfully to {}", recipient);
    }
    
    public void sendHtmlEmail(String recipient, String subject, String htmlMessage) {
        logger.info("=== HTML EMAIL NOTIFICATION ===");
        logger.info("To: {}", recipient);
        logger.info("Subject: {}", subject);
        logger.info("HTML Message: {}", htmlMessage);
        logger.info("===============================");
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        logger.info("HTML Email sent successfully to {}", recipient);
    }
}
