package com.driveeasy.crfms.module.payment.service;

import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.payment.model.RentalAgreement;
import org.springframework.stereotype.Service;

/**
 * Single Responsibility Principle (SRP) + Dependency Inversion Principle (DIP):
 * Dispatches OTP codes and signing confirmations via INotifier abstraction.
 */
@Service
public class AgreementNotificationService {

    private final INotifier notifier;

    public AgreementNotificationService(INotifier notifier) {
        this.notifier = notifier;
    }

    public void sendOtpNotification(Booking booking, RentalAgreement agreement) {
        notifier.send(
                booking.getCustomerId(),
                "Digital Rental Agreement OTP",
                "Your 6-digit OTP to digitally sign Booking #" + booking.getBookingNumber() + " is: " + agreement.getOtpCode(),
                "AGREEMENT_OTP"
        );
    }

    public void sendSignedConfirmation(Booking booking) {
        notifier.send(
                booking.getCustomerId(),
                "Rental Agreement Signed",
                "Rental Agreement for Booking #" + booking.getBookingNumber() + " has been digitally signed. Safe travels!",
                "AGREEMENT_SIGNED"
        );
    }
}
