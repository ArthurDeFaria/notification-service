package com.example.notificationservice.consumers;

import com.example.notificationservice.config.RabbitMQConfig;
import com.example.notificationservice.dtos.NotificationPayload;
import com.example.notificationservice.models.Notification;
import com.example.notificationservice.models.NotificationStatus;
import com.example.notificationservice.repositories.NotificationRepository;
import com.example.notificationservice.services.EmailService;
import com.example.notificationservice.services.TemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(NotificationConsumer.class);

    private final NotificationRepository notificationRepository;
    private final TemplateService templateService;
    private final EmailService emailService;

    public NotificationConsumer(NotificationRepository notificationRepository,
                                TemplateService templateService,
                                EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.templateService = templateService;
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receiveNotification(NotificationPayload payload) {
        logger.info("Message received from queue: {}", payload);

        // 1. Create and save initial notification record
        Notification notification = new Notification();
        notification.setRecipient(payload.getRecipient());
        notification.setSubject(payload.getSubject());
        notification.setTemplateId(payload.getTemplateId());
        notification.setContent(payload.getVariables());
        notification.setStatus(NotificationStatus.PENDING);

        Notification savedNotification = notificationRepository.save(notification);
        logger.info("Saved pending notification with ID: {}", savedNotification.getId());

        try {
            // 2. Process template
            String emailBody = templateService.processTemplate(
                "ola.html", // Using the sample template for now
                payload.getVariables()
            );

            // 3. Send email
            emailService.sendEmail(
                payload.getRecipient(),
                payload.getSubject(),
                emailBody
            );

            // 4. Update status to SENT
            savedNotification.setStatus(NotificationStatus.SENT);
            notificationRepository.save(savedNotification);
            logger.info("Notification ID {} successfully sent and status updated.", savedNotification.getId());

        } catch (Exception e) {
            logger.error("Failed to process notification ID {}: {}", savedNotification.getId(), e.getMessage());

            // 5. Update status to ERROR
            savedNotification.setStatus(NotificationStatus.ERROR);
            savedNotification.setErrorMessage(e.getMessage());
            notificationRepository.save(savedNotification);
            
            // 6. Rethrow to trigger DLQ
            throw new RuntimeException(e);
        }
    }
}
