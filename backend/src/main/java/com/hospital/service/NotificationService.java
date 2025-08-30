package com.hospital.service;

import com.hospital.dto.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.appointment-notifications}")
    private String appointmentNotificationsTopic;

    @Value("${kafka.topics.patient-notifications}")
    private String patientNotificationsTopic;

    @Value("${kafka.topics.user-notifications}")
    private String userNotificationsTopic;

    public void sendAppointmentNotification(NotificationEvent notification) {
        sendNotification(appointmentNotificationsTopic, notification);
    }

    public void sendPatientNotification(NotificationEvent notification) {
        sendNotification(patientNotificationsTopic, notification);
    }

    public void sendUserNotification(NotificationEvent notification) {
        sendNotification(userNotificationsTopic, notification);
    }

    // Simple convenience method for sending basic notifications
    public void sendNotification(String eventType, String message) {
        NotificationEvent notification = new NotificationEvent();
        notification.setId(UUID.randomUUID().toString());
        // For now, we'll use a default type and set the title
        notification.setType(NotificationEvent.NotificationType.SYSTEM_ALERT);
        notification.setTitle(eventType);
        notification.setMessage(message);
        notification.setTimestamp(java.time.LocalDateTime.now());
        sendNotification(userNotificationsTopic, notification);
    }

    private void sendNotification(String topic, NotificationEvent notification) {
        try {
            // Generate unique ID if not set
            if (notification.getId() == null) {
                notification.setId(UUID.randomUUID().toString());
            }

            logger.info("Sending notification to topic {}: {}", topic, notification);

            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, notification.getId(), notification);
            
            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    logger.error("Failed to send notification to topic {}: {}", topic, ex.getMessage(), ex);
                } else {
                    logger.info("Successfully sent notification to topic {}: {} with offset {}",
                            topic, notification.getId(), result.getRecordMetadata().offset());
                }
            });

        } catch (Exception e) {
            logger.error("Error sending notification to topic {}: {}", topic, e.getMessage(), e);
        }
    }

    // Convenience methods for different notification types
    public void notifyAppointmentCreated(String patientEmail, String doctorName, String appointmentDate) {
        NotificationEvent notification = new NotificationEvent(
                NotificationEvent.NotificationType.APPOINTMENT_CREATED,
                patientEmail,
                "Appointment Scheduled",
                String.format("Your appointment with Dr. %s has been scheduled for %s", doctorName, appointmentDate)
        );
        notification.setPriority(NotificationEvent.Priority.HIGH);
        sendAppointmentNotification(notification);
    }

    public void notifyAppointmentCancelled(String patientEmail, String doctorName, String appointmentDate) {
        NotificationEvent notification = new NotificationEvent(
                NotificationEvent.NotificationType.APPOINTMENT_CANCELLED,
                patientEmail,
                "Appointment Cancelled",
                String.format("Your appointment with Dr. %s scheduled for %s has been cancelled", doctorName, appointmentDate)
        );
        notification.setPriority(NotificationEvent.Priority.HIGH);
        sendAppointmentNotification(notification);
    }

    public void notifyAppointmentReminder(String patientEmail, String doctorName, String appointmentDate) {
        NotificationEvent notification = new NotificationEvent(
                NotificationEvent.NotificationType.APPOINTMENT_REMINDER,
                patientEmail,
                "Appointment Reminder",
                String.format("Reminder: You have an appointment with Dr. %s tomorrow at %s", doctorName, appointmentDate)
        );
        notification.setPriority(NotificationEvent.Priority.NORMAL);
        sendAppointmentNotification(notification);
    }

    public void notifyPatientRegistered(String patientEmail, String patientName) {
        NotificationEvent notification = new NotificationEvent(
                NotificationEvent.NotificationType.PATIENT_REGISTERED,
                patientEmail,
                "Welcome to Hospital Management System",
                String.format("Dear %s, your registration has been completed successfully.", patientName)
        );
        notification.setPriority(NotificationEvent.Priority.NORMAL);
        sendPatientNotification(notification);
    }

    public void notifyUserCreated(String userEmail, String userName, String role) {
        NotificationEvent notification = new NotificationEvent(
                NotificationEvent.NotificationType.USER_CREATED,
                userEmail,
                "Account Created",
                String.format("Hello %s, your account has been created with role: %s", userName, role)
        );
        notification.setPriority(NotificationEvent.Priority.NORMAL);
        sendUserNotification(notification);
    }

    public void sendSystemAlert(String recipient, String message) {
        NotificationEvent notification = new NotificationEvent(
                NotificationEvent.NotificationType.SYSTEM_ALERT,
                recipient,
                "System Alert",
                message
        );
        notification.setPriority(NotificationEvent.Priority.URGENT);
        sendUserNotification(notification);
    }
}
