package com.driveeasy.crfms.module.booking.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.booking.model.BookingStatus;
import com.driveeasy.crfms.module.booking.repository.BookingRepository;
import com.driveeasy.crfms.module.maintenance.contract.IMaintenanceScheduling;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.payment.model.Payment;
import com.driveeasy.crfms.module.payment.model.PaymentMethod;
import com.driveeasy.crfms.module.payment.model.PaymentType;
import com.driveeasy.crfms.module.payment.model.RentalAgreement;
import com.driveeasy.crfms.module.payment.repository.PaymentRepository;
import com.driveeasy.crfms.module.payment.service.AgreementNotificationService;
import com.driveeasy.crfms.module.payment.service.AgreementRepository;
import com.driveeasy.crfms.module.payment.service.BillingCalculator;
import com.driveeasy.crfms.module.user.model.Customer;
import com.driveeasy.crfms.module.user.model.VerificationStatus;
import com.driveeasy.crfms.module.user.repository.CustomerRepository;
import com.driveeasy.crfms.module.vehicle.contract.SelfDrivable;
import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.driveeasy.crfms.module.vehicle.model.VehicleStatus;
import com.driveeasy.crfms.module.vehicle.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Dependency Inversion Principle (DIP):
 * Depends on INotifier and IMaintenanceScheduling abstractions.
 */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final PaymentRepository paymentRepository;
    private final AgreementRepository agreementRepository;
    private final BillingCalculator billingCalculator;
    private final AgreementNotificationService agreementNotificationService;
    private final IMaintenanceScheduling maintenanceScheduling;
    private final INotifier notifier;

    public BookingService(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository,
            VehicleRepository vehicleRepository,
            PaymentRepository paymentRepository,
            AgreementRepository agreementRepository,
            BillingCalculator billingCalculator,
            AgreementNotificationService agreementNotificationService,
            IMaintenanceScheduling maintenanceScheduling,
            INotifier notifier
    ) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.paymentRepository = paymentRepository;
        this.agreementRepository = agreementRepository;
        this.billingCalculator = billingCalculator;
        this.agreementNotificationService = agreementNotificationService;
        this.maintenanceScheduling = maintenanceScheduling;
        this.notifier = notifier;
    }

    @Transactional
    public Booking createBooking(
            Long customerId,
            Long vehicleId,
            LocalDate pickupDate,
            LocalDate returnDate,
            Long pickupBranchId,
            Long returnBranchId,
            boolean withDriver,
            PaymentMethod paymentMethod
    ) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessRuleException("Customer not found", HttpStatus.NOT_FOUND));

        // 1. Blacklist Guard
        if (customer.isBlacklisted()) {
            throw new BusinessRuleException("Booking blocked: Your account is blacklisted. Reason: " +
                    (customer.getBlacklistReason() != null ? customer.getBlacklistReason() : "Policy violation"), HttpStatus.FORBIDDEN);
        }

        // 2. Verification & License Expiry Guard
        if (customer.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new BusinessRuleException("Booking blocked: Your CNIC & Driving License verification is " +
                    customer.getVerificationStatus() + ". Please wait for Branch Staff approval.");
        }
        if (!withDriver && !customer.isLicenseValid(returnDate != null ? returnDate : LocalDate.now())) {
            throw new BusinessRuleException("Booking blocked: Your Driving License is expired or invalid for the rental period.");
        }

        // 3. Under-21 Age Gate for Self-Drive
        if (!withDriver && !customer.isAtLeast21()) {
            throw new BusinessRuleException("Self-drive booking blocked: Customers under 21 years old (your age: " +
                    customer.getAge() + ") are strictly restricted to Chauffeur-Driven bookings.");
        }

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new BusinessRuleException("Vehicle not found", HttpStatus.NOT_FOUND));

        // 4. LSP Guard: LuxuryCar does not implement SelfDrivable
        if (!withDriver && !(vehicle instanceof SelfDrivable)) {
            throw new BusinessRuleException("LSP Rule: " + vehicle.getCategory() +
                    " (" + vehicle.getMake() + " " + vehicle.getModel() + ") is strictly Chauffeur-Driven only.");
        }

        // 5. Vehicle Status & Maintenance Guard
        if (vehicle.getStatus() == VehicleStatus.UNDER_MAINTENANCE || vehicle.getStatus() == VehicleStatus.DEACTIVATED) {
            throw new BusinessRuleException("Vehicle is currently unavailable (" + vehicle.getStatus() + ").");
        }
        if (maintenanceScheduling.isVehicleBlockedByMaintenance(vehicleId)) {
            throw new BusinessRuleException("Vehicle is blocked due to an OVERDUE maintenance schedule.");
        }

        // 6. Double-Booking Prevention
        if (pickupDate == null || returnDate == null || returnDate.isBefore(pickupDate)) {
            throw new BusinessRuleException("Invalid pickup/return dates.");
        }
        if (!bookingRepository.findOverlappingBookings(vehicleId, pickupDate, returnDate).isEmpty()) {
            throw new BusinessRuleException("Vehicle is already booked for the selected date range.", HttpStatus.CONFLICT);
        }

        int days = billingCalculator.calculateDays(pickupDate, returnDate);
        double rentalCost = vehicle.calculateRent(days, withDriver);

        Booking booking = new Booking();
        booking.setBookingNumber("DE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setCustomerId(customerId);
        booking.setVehicleId(vehicleId);
        booking.setPickupDate(pickupDate);
        booking.setReturnDate(returnDate);
        booking.setPickupBranchId(pickupBranchId != null ? pickupBranchId : vehicle.getBranchId());
        booking.setReturnBranchId(returnBranchId != null ? returnBranchId : vehicle.getBranchId());
        booking.setWithDriver(withDriver);
        booking.setRentalCost(rentalCost);
        booking.setSecurityDeposit(BillingCalculator.DEFAULT_SECURITY_DEPOSIT);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);

        // Transition Vehicle -> BOOKED
        vehicle.setStatus(VehicleStatus.BOOKED);
        vehicleRepository.save(vehicle);

        // Record Deposit + Rental Payment
        Payment payment = new Payment();
        payment.setBookingId(saved.getBookingId());
        payment.setAmount(rentalCost + saved.getSecurityDeposit());
        payment.setMethod(paymentMethod != null ? paymentMethod : PaymentMethod.CREDIT_CARD);
        payment.setPaymentType(PaymentType.BOOKING_DEPOSIT);
        payment.setStatus("PAID");
        payment.setReceiptNo("RCP-" + System.currentTimeMillis() % 1000000);
        paymentRepository.save(payment);

        // Generate Digital RentalAgreement + OTP
        RentalAgreement agreement = new RentalAgreement();
        agreement.setBookingId(saved.getBookingId());
        agreement.setTermsContent("1. Customer agrees to return " + vehicle.getMake() + " " + vehicle.getModel() +
                " (" + vehicle.getRegistrationNo() + ") by " + returnDate + ".\n" +
                "2. Daily mileage allowance: 200 km/day (excess 25 PKR/km). Fuel deficit: 280 PKR/litre.\n" +
                "3. Late return fee: 500 PKR/hr after 30-min grace period.\n" +
                "4. Security deposit of PKR 15,000 is held and reconciled upon return inspection.");
        agreement.generateOTP();
        RentalAgreement savedAgreement = agreementRepository.save(agreement);

        notifier.send(customerId, "Booking Confirmed",
                "Booking #" + saved.getBookingNumber() + " for " + vehicle.getMake() + " " + vehicle.getModel() +
                        " is confirmed. Total paid: PKR " + String.format("%,.0f", payment.getAmount()),
                "BOOKING_CONFIRMED");
        agreementNotificationService.sendOtpNotification(saved, savedAgreement);

        return saved;
    }

    @Transactional
    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking not found", HttpStatus.NOT_FOUND));

        if (booking.getStatus() == BookingStatus.ACTIVE || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot cancel an active or completed booking.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return booking;
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);

        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId()).orElse(null);
        if (vehicle != null && vehicle.getStatus() == VehicleStatus.BOOKED) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        }

        Payment refund = new Payment();
        refund.setBookingId(bookingId);
        refund.setAmount(booking.getRentalCost() + booking.getSecurityDeposit());
        refund.setMethod(PaymentMethod.BANK_TRANSFER);
        refund.setPaymentType(PaymentType.DEPOSIT_REFUND);
        refund.setStatus("REFUNDED");
        refund.setReceiptNo("RFD-" + System.currentTimeMillis() % 1000000);
        paymentRepository.save(refund);

        notifier.send(booking.getCustomerId(), "Booking Cancelled & Refunded",
                "Booking #" + booking.getBookingNumber() + " has been cancelled. Refund of PKR " +
                        String.format("%,.0f", refund.getAmount()) + " has been initiated.",
                "BOOKING_CANCELLED");

        return saved;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getBookingsForCustomer(Long customerId) {
        return bookingRepository.findByCustomerIdOrderByBookingIdDesc(customerId);
    }

    public List<Booking> getChauffeurBookings() {
        return bookingRepository.findByWithDriverTrueAndStatusIn(List.of(BookingStatus.CONFIRMED, BookingStatus.ACTIVE));
    }
}
