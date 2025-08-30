package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class NotificationEvent {

    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private NotificationType type;

    @JsonProperty("recipient")
    private String recipient;

    @JsonProperty("title")
    private String title;

    @JsonProperty("message")
    private String message;

    @JsonProperty("data")
    private Object data;

    @JsonProperty("timestamp")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    @JsonProperty("priority")
    private Priority priority;

    public NotificationEvent() {
        this.timestamp = LocalDateTime.now();
        this.priority = Priority.NORMAL;
    }

    public NotificationEvent(NotificationType type, String recipient, String title, String message) {
        this();
        this.type = type;
        this.recipient = recipient;
        this.title = title;
        this.message = message;
    }

    public NotificationEvent(NotificationType type, String recipient, String title, String message, Object data) {
        this(type, recipient, title, message);
        this.data = data;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public enum NotificationType {
        APPOINTMENT_CREATED,
        APPOINTMENT_UPDATED,
        APPOINTMENT_CANCELLED,
        APPOINTMENT_REMINDER,
        PATIENT_REGISTERED,
        PATIENT_UPDATED,
        USER_CREATED,
        USER_UPDATED,
        SYSTEM_ALERT
    }

    public enum Priority {
        LOW,
        NORMAL,
        HIGH,
        URGENT
    }

    @Override
    public String toString() {
        return "NotificationEvent{" +
                "id='" + id + '\'' +
                ", type=" + type +
                ", recipient='" + recipient + '\'' +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", priority=" + priority +
                '}';
    }
}
