package com.fintrack.notification.listener;

import com.fintrack.notification.config.KafkaConfig;
import com.fintrack.notification.document.Notification;
import com.fintrack.notification.event.BudgetAlertEvent;
import com.fintrack.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BudgetAlertListener {

    private static final Logger log = LoggerFactory.getLogger(BudgetAlertListener.class);

    private final NotificationRepository notificationRepository;

    public BudgetAlertListener(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @KafkaListener(
        topics           = KafkaConfig.BUDGET_ALERT_TOPIC,
        groupId          = "notification-service-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleBudgetAlert(BudgetAlertEvent event) {
        log.info("Budget alert received: user={}, category={}, spent={}, limit={}",
                event.userId(), event.category(), event.spentAmount(), event.limitAmount());

        Notification notification = new Notification(
                event.userId(),
                event.category(),
                event.period(),
                event.limitAmount(),
                event.spentAmount()
        );

        notificationRepository.save(notification);

        log.info("Notification saved: id={}, message={}",
                notification.getId(), notification.getMessage());
    }
}
