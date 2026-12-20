package com.campuscare.service;

import com.campuscare.entity.Notification;
import com.campuscare.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notifyUser(Long userId, String title, String message, String type, String entityType, Long entityId) {
        if (userId == null) return;
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type != null ? type : "SYSTEM");
        n.setRelatedEntityType(entityType);
        n.setRelatedEntityId(entityId);
        n.setIsRead(false);
        notificationRepository.save(n);
    }
}
