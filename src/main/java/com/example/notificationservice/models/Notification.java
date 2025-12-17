package com.example.notificationservice.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "notifications")
@Getter
@Setter
public class Notification {

    @Id
    private String id;

    private String channel = "EMAIL"; // Default channel as per spec

    private String recipient;

    private String subject;

    private String templateId;

    private Map<String, Object> content;

    private NotificationStatus status;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private String errorMessage;
}
