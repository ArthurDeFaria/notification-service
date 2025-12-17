package com.example.notificationservice.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Map;

@Getter
@Setter
@ToString
public class NotificationPayload {
    private String recipient;
    private String subject;
    private String templateId;
    private Map<String, Object> variables;
}
