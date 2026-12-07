package com.driveeasy.crfms.module.notification.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.notification.adapter.EmailNotifier;
import com.driveeasy.crfms.module.notification.adapter.InAppNotifier;
import com.driveeasy.crfms.module.notification.adapter.SMSNotifier;
import com.driveeasy.crfms.module.notification.adapter.WhatsAppNotifier;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.notification.model.Notification;
import com.driveeasy.crfms.module.notification.repository.NotificationRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Dependency Inversion Principle (DIP):
 * @Primary composite INotifier dispatching persistent PostgreSQL notifications
 * alongside simulated SMS, Email, and WhatsApp channels.
 */
@Service
@Primary
public class NotificationService implements INotifier {

    private final List<INotifier> adapters;
    private final NotificationRepository notificationRepository;

    public NotificationService(
            InAppNotifier inAppNotifier,
            SMSNotifier smsNotifier,
            EmailNotifier emailNotifier,
            WhatsAppNotifier whatsAppNotifier,
            NotificationRepository notificationRepository
    ) {
        this.adapters = List.of(inAppNotifier, smsNotifier, emailNotifier, whatsAppNotifier);
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void send(Long recipientId, String title, String message, String type) {
        if (recipientId == null) return;
        for (INotifier adapter : adapters) {
            adapter.send(recipientId, title, message, type);
        }
    }

    public List<Notification> getForUser(Long userId) {
        return notificationRepository.findByRecipientIdOrderBySentAtDesc(userId);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(userId);
    }

    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BusinessRuleException("Notification not found", HttpStatus.NOT_FOUND));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    public void markAllAsRead(Long userId) {
        List<Notification> list = notificationRepository.findByRecipientIdOrderBySentAtDesc(userId);
        list.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(list);
    }
}
