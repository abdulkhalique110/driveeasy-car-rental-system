package com.driveeasy.crfms.module.notification.adapter;

import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.notification.model.Notification;
import com.driveeasy.crfms.module.notification.repository.NotificationRepository;
import org.springframework.stereotype.Component;

@Component
public class InAppNotifier implements INotifier {

    private final NotificationRepository notificationRepository;

    public InAppNotifier(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void send(Long recipientId, String title, String message, String type) {
        Notification notification = new Notification(recipientId, title, message, type);
        notificationRepository.save(notification);
    }
}
