package com.example.sistemafila.infrastructure.notification;

import com.example.sistemafila.domain.model.QueueEntry;

public interface NotificationService {

    void notifyClientCalled(QueueEntry entry);
}
