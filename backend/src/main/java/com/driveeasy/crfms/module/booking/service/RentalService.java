package com.driveeasy.crfms.module.booking.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.booking.model.BookingStatus;
import com.driveeasy.crfms.module.booking.model.Rental;
import com.driveeasy.crfms.module.booking.model.RentalStatus;
import com.driveeasy.crfms.module.booking.repository.BookingRepository;
import com.driveeasy.crfms.module.booking.repository.RentalRepository;
import com.driveeasy.crfms.module.maintenance.contract.IMaintenanceScheduling;
import com.driveeasy.crfms.module.maintenance.model.Inspection;
import com.driveeasy.crfms.module.maintenance.model.InspectionType;
import com.driveeasy.crfms.module.maintenance.repository.InspectionRepository;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.payment.model.*;
import com.driveeasy.crfms.module.payment.repository.InvoiceRepository;
import com.driveeasy.crfms.module.payment.repository.PaymentRepository;
import com.driveeasy.crfms.module.payment.service.BillingCalculator;
import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.driveeasy.crfms.module.vehicle.model.VehicleStatus;
import com.driveeasy.crfms.module.vehicle.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RentalService {

    private final BookingRepository bookingRepository;
    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final InspectionRepository inspectionRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final BillingCalculator billingCalculator;
    private final IMaintenanceScheduling maintenanceScheduling;
    private final INotifier notifier;

    public RentalService(
            BookingRepository bookingRepository,
            RentalRepository rentalRepository,
            VehicleRepository vehicleRepository,
            InspectionRepository inspectionRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            BillingCalculator billingCalculator,
            IMaintenanceScheduling maintenanceScheduling,
            INotifier notifier
    ) {
        this.bookingRepository = bookingRepository;
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.inspectionRepository = inspectionRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.billingCalculator = billingCalculator;
        this.maintenanceScheduling = maintenanceScheduling;
        this.notifier = notifier;
    }

    @Transactional
    public Rental processPickupInspection(
            Long bookingId,
            double pickupOdometer,
            double pickupFuelLevel,
            String checklistJson,
            String photoUrls
    ) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking not found", HttpStatus.NOT_FOUND));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("Pickup inspection requires a CONFIRMED booking.");
        }

        Rental rental = new Rental();
        rental.setBookingId(bookingId);
        rental.setActualPickupTime(LocalDateTime.now());
        rental.setPickupOdometer(pickupOdometer);
        rental.setPickupFuelLevel(pickupFuelLevel);
        rental.setStatus(RentalStatus.ACTIVE);
        Rental savedRental = rentalRepository.save(rental);

        Inspection inspection = new Inspection();
        inspection.setRentalId(savedRental.getRentalId());
        inspection.setType(InspectionType.PICKUP);
        inspection.setOdometer(pickupOdometer);
        inspection.setFuelLevel(pickupFuelLevel);
        inspection.setChecklistJson(checklistJson != null ? checklistJson : "{\"exterior\":\"OK\",\"interior\":\"OK\",\"tires\":\"OK\"}");
        inspection.setPhotoUrls(photoUrls);
        inspectionRepository.save(inspection);

        booking.setStatus(BookingStatus.ACTIVE);
        bookingRepository.save(booking);

        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId())
                .orElseThrow(() -> new BusinessRuleException("Vehicle not found", HttpStatus.NOT_FOUND));
        vehicle.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(vehicle);

        notifier.send(booking.getCustomerId(), "Vehicle Handover Complete",
                "Pickup inspection completed for Booking #" + booking.getBookingNumber() + ". Enjoy your ride!",
                "PICKUP_COMPLETE");

        return savedRental;
    }

    @Transactional
    public Invoice processReturnInspection(
            Long rentalId,
            LocalDateTime actualReturnTime,
            double returnOdometer,
            double returnFuelLevel,
            String checklistJson,
            String photoUrls,
            String damageNotes,
            double repairCostEstimate,
            int tollPlazasPassed,
            double tollReceiptTotal
    ) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new BusinessRuleException("Rental not found", HttpStatus.NOT_FOUND));

        if (rental.getStatus() == RentalStatus.CLOSED) {
            throw new BusinessRuleException("Rental is already closed.");
        }

        Booking booking = bookingRepository.findById(rental.getBookingId())
                .orElseThrow(() -> new BusinessRuleException("Booking not found", HttpStatus.NOT_FOUND));

        LocalDateTime returnTs = actualReturnTime != null ? actualReturnTime : LocalDateTime.now();
        rental.setActualReturnTime(returnTs);
        rental.setReturnOdometer(returnOdometer);
        rental.setReturnFuelLevel(returnFuelLevel);
        rental.setStatus(RentalStatus.CLOSED);
        rentalRepository.save(rental);

        Inspection inspection = new Inspection();
        inspection.setRentalId(rentalId);
        inspection.setType(InspectionType.RETURN);
        inspection.setOdometer(returnOdometer);
        inspection.setFuelLevel(returnFuelLevel);
        inspection.setChecklistJson(checklistJson != null ? checklistJson : "{\"exterior\":\"Checked\",\"interior\":\"Checked\"}");
        inspection.setDamageNotes(damageNotes);
        inspection.setPhotoUrls(photoUrls);
        inspectionRepository.save(inspection);

        // Assignment 4 Collaboration Trace: Polymorphic Charge instantiation
        List<Charge> charges = new ArrayList<>();
        LocalDateTime agreedReturnTs = booking.getReturnDate().atTime(18, 0);
        charges.add(new LateReturnCharge(rentalId, agreedReturnTs, returnTs));
        charges.add(new FuelCharge(rentalId, rental.getPickupFuelLevel(), returnFuelLevel));

        int days = billingCalculator.calculateDays(booking.getPickupDate(), booking.getReturnDate());
        double kmDriven = Math.max(0.0, returnOdometer - rental.getPickupOdometer());
        charges.add(new ExtraMileageCharge(rentalId, days, kmDriven));

        if (repairCostEstimate > 0 || (damageNotes != null && !damageNotes.isBlank())) {
            charges.add(new DamageCharge(rentalId, damageNotes, repairCostEstimate, photoUrls != null ? 1 : 0));
        }
        if (tollPlazasPassed > 0 || tollReceiptTotal > 0) {
            charges.add(new TollTaxCharge(rentalId, tollPlazasPassed, tollReceiptTotal));
        }
        if (booking.getPickupBranchId() != null && booking.getReturnBranchId() != null
                && !booking.getPickupBranchId().equals(booking.getReturnBranchId())) {
            charges.add(new InterBranchReturnCharge(rentalId, booking.getPickupBranchId(), booking.getReturnBranchId()));
        }
        if (booking.isWithDriver()) {
            charges.add(new DriverAllowanceCharge(rentalId, days, true));
        }

        // Open/Closed Principle: Invoice iterates List<Charge> polymorphically
        Invoice invoice = new Invoice();
        invoice.setRentalId(rentalId);
        invoice.setBaseRentalCost(booking.getRentalCost());
        invoice.setSecurityDepositApplied(booking.getSecurityDeposit());
        invoice.setCharges(charges);
        invoice.calculateGrandTotal();
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // Record Settlement / Refund Payment
        Payment settlement = new Payment();
        settlement.setBookingId(booking.getBookingId());
        settlement.setInvoiceId(savedInvoice.getInvoiceId());
        settlement.setMethod(PaymentMethod.CASH);
        settlement.setStatus("COMPLETED");
        settlement.setReceiptNo("STL-" + System.currentTimeMillis() % 1000000);
        if (savedInvoice.getNetPayable() < 0) {
            settlement.setPaymentType(PaymentType.DEPOSIT_REFUND);
            settlement.setAmount(Math.abs(savedInvoice.getNetPayable()));
        } else {
            settlement.setPaymentType(PaymentType.FINAL_SETTLEMENT);
            settlement.setAmount(savedInvoice.getNetPayable());
        }
        paymentRepository.save(settlement);

        booking.setStatus(BookingStatus.COMPLETED);
        bookingRepository.save(booking);

        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId())
                .orElseThrow(() -> new BusinessRuleException("Vehicle not found", HttpStatus.NOT_FOUND));
        vehicle.setMileage(Math.max(vehicle.getMileage(), returnOdometer));
        vehicle.setBranchId(booking.getReturnBranchId());

        boolean hasDamage = repairCostEstimate > 0 || (damageNotes != null && !damageNotes.isBlank());
        if (hasDamage || maintenanceScheduling.isVehicleBlockedByMaintenance(vehicle.getVehicleId())) {
            vehicle.setStatus(VehicleStatus.UNDER_MAINTENANCE);
        } else {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
        }
        vehicleRepository.save(vehicle);

        String settlementMsg = savedInvoice.getNetPayable() < 0
                ? String.format("Refund owed to you: PKR %,.2f", Math.abs(savedInvoice.getNetPayable()))
                : String.format("Additional balance due: PKR %,.2f", savedInvoice.getNetPayable());

        notifier.send(booking.getCustomerId(), "Return Inspection & Invoice Ready",
                "Rental for Booking #" + booking.getBookingNumber() + " is closed. " + settlementMsg,
                "INVOICE_SETTLED");

        return savedInvoice;
    }

    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    public List<Rental> getActiveRentals() {
        return rentalRepository.findByStatus(RentalStatus.ACTIVE);
    }

    public Rental getRentalByBooking(Long bookingId) {
        return rentalRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Rental not found for booking", HttpStatus.NOT_FOUND));
    }
}
