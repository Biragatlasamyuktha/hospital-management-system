package com.hospital.controller;

import com.hospital.dto.NotificationEvent;
import com.hospital.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/test")
    public ResponseEntity<String> testNotification(@RequestParam String email, 
                                                 @RequestParam String message) {
        try {
            NotificationEvent notification = new NotificationEvent(
                NotificationEvent.NotificationType.SYSTEM_ALERT,
                email,
                "Test Notification",
                message
            );
            
            notificationService.sendUserNotification(notification);
            
            return ResponseEntity.ok("Test notification sent successfully to " + email);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send notification: " + e.getMessage());
        }
    }

    @PostMapping("/appointment-reminder")
    public ResponseEntity<String> sendAppointmentReminder(@RequestParam String patientEmail,
                                                         @RequestParam String doctorName,
                                                         @RequestParam String appointmentDate) {
        try {
            notificationService.notifyAppointmentReminder(patientEmail, doctorName, appointmentDate);
            return ResponseEntity.ok("Appointment reminder sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send reminder: " + e.getMessage());
        }
    }

    @PostMapping("/system-alert")
    public ResponseEntity<String> sendSystemAlert(@RequestParam String recipient,
                                                 @RequestParam String message) {
        try {
            notificationService.sendSystemAlert(recipient, message);
            return ResponseEntity.ok("System alert sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send alert: " + e.getMessage());
        }
    }

    @PostMapping("/broadcast")
    public ResponseEntity<String> broadcastMessage(@RequestParam String title,
                                                  @RequestParam String message,
                                                  @RequestParam String recipients) {
        try {
            String[] recipientList = recipients.split(",");
            int count = 0;
            
            for (String recipient : recipientList) {
                NotificationEvent notification = new NotificationEvent(
                    NotificationEvent.NotificationType.SYSTEM_ALERT,
                    recipient.trim(),
                    title,
                    message
                );
                notification.setPriority(NotificationEvent.Priority.HIGH);
                notificationService.sendUserNotification(notification);
                count++;
            }
            
            return ResponseEntity.ok("Broadcast message sent to " + count + " recipients");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send broadcast: " + e.getMessage());
        }
    }
}
