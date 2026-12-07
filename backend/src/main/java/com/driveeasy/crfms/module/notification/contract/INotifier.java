package com.driveeasy.crfms.module.notification.contract;

/**
 * Dependency Inversion Principle (DIP):
 * High-level BookingService and AgreementNotificationService depend on this abstraction
 * rather than concrete notification channels.
 */
public interface INotifier {
    void send(Long recipientId, String title, String message, String type);
}
