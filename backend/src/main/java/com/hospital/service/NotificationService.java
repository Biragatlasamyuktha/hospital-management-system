package com.hospital.service;

import com.hospital.dto.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    public void sendAppointmentNotification(NotificationEvent notification) {
        sendNotification("appointment", notification);
    }

    public void sendPatientNotification(NotificationEvent notification) {
        sendNotification("patient", notification);
    }

    public void sendUserNotification(NotificationEvent notification) {
        sendNotification("user", notification);
    }

    public void sendNotification(String eventType, String message) {
        NotificationEvent notification = new NotificationEvent();
        notification.setId(UUID.randomUUID().toString());
        notification.setType(NotificationEvent.NotificationType.SYSTEM_ALERT);
        notification.setTitle(eventType);
        notification.setMessage(message);
        notification.setTimestamp(java.time.LocalDateTime.now());
        sendNotification("user", notification);
    }

    private void sendNotification(String topic, NotificationEvent notification) {
        logger.info("Stub: Would send notification to topic {}: {}", topic, notification);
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