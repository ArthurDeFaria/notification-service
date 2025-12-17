package com.example.notificationservice.services;

import java.util.Map;

public interface TemplateService {
    String processTemplate(String templateName, Map<String, Object> variables);
}
