package com.example.sistemafila.infrastructure.notification;

import com.example.sistemafila.domain.model.QueueEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingNotificationService implements NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingNotificationService.class);

    @Override
    public void notifyClientCalled(QueueEntry entry) {
        LOGGER.info("Notificação enviada para {} ({}): você foi chamado para atendimento na categoria {} com prioridade {}",
                entry.getName(), entry.getContact(), entry.getCategory(), entry.getPriority());
    }
}
