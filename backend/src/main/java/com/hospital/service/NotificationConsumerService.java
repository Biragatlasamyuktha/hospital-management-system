package com.hospital.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationConsumerService.class);

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmailService emailService; // We'll create this next

    @KafkaListener(topics = "${kafka.topics.appointment-notifications}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeAppointmentNotifications(@Payload String message,
                                               @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                               @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                               @Header(KafkaHeaders.OFFSET) long offset,
                                               Acknowledgment acknowledgment) {
        try {
            logger.info("Received appointment notification from topic: {}, partition: {}, offset: {}", topic, partition, offset);
            
            NotificationEvent notification = objectMapper.readValue(message, NotificationEvent.class);
            processAppointmentNotification(notification);
            
            acknowledgment.acknowledge();
            logger.info("Successfully processed appointment notification: {}", notification.getId());
        } catch (Exception e) {
            logger.error("Error processing appointment notification: {}", e.getMessage(), e);
            // In a real-world scenario, you might want to send to a dead letter queue
        }
    }

    @KafkaListener(topics = "${kafka.topics.patient-notifications}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumePatientNotifications(@Payload String message,
                                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                          @Header(KafkaHeaders.OFFSET) long offset,
                                          Acknowledgment acknowledgment) {
        try {
            logger.info("Received patient notification from topic: {}, partition: {}, offset: {}", topic, partition, offset);
            
            NotificationEvent notification = objectMapper.readValue(message, NotificationEvent.class);
            processPatientNotification(notification);
            
            acknowledgment.acknowledge();
            logger.info("Successfully processed patient notification: {}", notification.getId());
        } catch (Exception e) {
            logger.error("Error processing patient notification: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "${kafka.topics.user-notifications}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeUserNotifications(@Payload String message,
                                       @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                       @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                       @Header(KafkaHeaders.OFFSET) long offset,
                                       Acknowledgment acknowledgment) {
        try {
            logger.info("Received user notification from topic: {}, partition: {}, offset: {}", topic, partition, offset);
            
            NotificationEvent notification = objectMapper.readValue(message, NotificationEvent.class);
            processUserNotification(notification);
            
            acknowledgment.acknowledge();
            logger.info("Successfully processed user notification: {}", notification.getId());
        } catch (Exception e) {
            logger.error("Error processing user notification: {}", e.getMessage(), e);
        }
    }

    private void processAppointmentNotification(NotificationEvent notification) {
        logger.info("Processing appointment notification: {}", notification);
        
        // Send email notification
        sendEmailNotification(notification);
        
        // Add other notification channels here (SMS, Push notifications, etc.)
        // sendSmsNotification(notification);
        // sendPushNotification(notification);
    }

    private void processPatientNotification(NotificationEvent notification) {
        logger.info("Processing patient notification: {}", notification);
        
        // Send email notification
        sendEmailNotification(notification);
        
        // Store notification in database for patient dashboard
        // saveNotificationToDatabase(notification);
    }

    private void processUserNotification(NotificationEvent notification) {
        logger.info("Processing user notification: {}", notification);
        
        // Send email notification
        sendEmailNotification(notification);
        
        // Handle system alerts with higher priority
        if (notification.getType() == NotificationEvent.NotificationType.SYSTEM_ALERT) {
            handleSystemAlert(notification);
        }
    }

    private void sendEmailNotification(NotificationEvent notification) {
        try {
            emailService.sendEmail(
                notification.getRecipient(),
                notification.getTitle(),
                notification.getMessage()
            );
            logger.info("Email sent successfully for notification: {}", notification.getId());
        } catch (Exception e) {
            logger.error("Failed to send email for notification {}: {}", notification.getId(), e.getMessage());
        }
    }

    private void handleSystemAlert(NotificationEvent notification) {
        logger.warn("SYSTEM ALERT: {}", notification.getMessage());
        
        // Additional handling for urgent system alerts
        // Could send to multiple channels, escalate to administrators, etc.
        
        // Example: Send to all administrators
        // List<User> admins = userService.findUsersByRole(Role.ADMIN);
        // for (User admin : admins) {
        //     emailService.sendEmail(admin.getEmail(), notification.getTitle(), notification.getMessage());
        // }
    }
}
