package com.driveeasy.crfms.module.payment.controller;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.booking.model.Rental;
import com.driveeasy.crfms.module.booking.repository.BookingRepository;
import com.driveeasy.crfms.module.booking.repository.RentalRepository;
import com.driveeasy.crfms.module.payment.model.Invoice;
import com.driveeasy.crfms.module.payment.model.Payment;
import com.driveeasy.crfms.module.payment.model.RentalAgreement;
import com.driveeasy.crfms.module.payment.repository.InvoiceRepository;
import com.driveeasy.crfms.module.payment.repository.PaymentRepository;
import com.driveeasy.crfms.module.payment.service.AgreementNotificationService;
import com.driveeasy.crfms.module.payment.service.AgreementPDFGenerator;
import com.driveeasy.crfms.module.payment.service.AgreementRepository;
import com.driveeasy.crfms.module.user.model.Customer;
import com.driveeasy.crfms.module.user.repository.CustomerRepository;
import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.driveeasy.crfms.module.vehicle.repository.VehicleRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final AgreementRepository agreementRepository;
    private final AgreementNotificationService agreementNotificationService;
    private final AgreementPDFGenerator pdfGenerator;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;

    public PaymentController(
            AgreementRepository agreementRepository,
            AgreementNotificationService agreementNotificationService,
            AgreementPDFGenerator pdfGenerator,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            RentalRepository rentalRepository,
            CustomerRepository customerRepository,
            VehicleRepository vehicleRepository
    ) {
        this.agreementRepository = agreementRepository;
        this.agreementNotificationService = agreementNotificationService;
        this.pdfGenerator = pdfGenerator;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<Payment>> getPaymentsForBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(paymentRepository.findByBookingId(bookingId));
    }

    @GetMapping("/agreements/booking/{bookingId}")
    public ResponseEntity<RentalAgreement> getAgreementByBooking(@PathVariable Long bookingId) {
        RentalAgreement agreement = agreementRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Rental agreement not generated yet", HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(agreement);
    }

    @PostMapping("/agreements/booking/{bookingId}/send-otp")
    public ResponseEntity<RentalAgreement> generateAndSendOtp(@PathVariable Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking not found", HttpStatus.NOT_FOUND));

        RentalAgreement agreement = agreementRepository.findByBookingId(bookingId)
                .orElseGet(() -> {
                    RentalAgreement ag = new RentalAgreement();
                    ag.setBookingId(bookingId);
                    ag.setTermsContent("1. Customer agrees to return the vehicle in the same condition on " + booking.getReturnDate() +
                            ".\n2. Fuel deficit is billed at 280 PKR/litre. Late returns carry 500 PKR/hr after 30 min grace.\n" +
                            "3. Daily mileage limit is 200 km/day; excess is 25 PKR/km.\n" +
                            "4. Security deposit of PKR 15,000 is reconciled upon return inspection.");
                    return ag;
                });

        agreement.generateOTP();
        RentalAgreement saved = agreementRepository.save(agreement);
        agreementNotificationService.sendOtpNotification(booking, saved);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/agreements/booking/{bookingId}/verify-otp")
    public ResponseEntity<RentalAgreement> verifyOtp(@PathVariable Long bookingId, @RequestBody Map<String, String> body) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking not found", HttpStatus.NOT_FOUND));
        RentalAgreement agreement = agreementRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Agreement not found", HttpStatus.NOT_FOUND));

        String otp = body.get("otp");
        if (!agreement.verifyOTP(otp)) {
            throw new BusinessRuleException("Invalid OTP code. Please check your notifications and try again.");
        }
        RentalAgreement saved = agreementRepository.save(agreement);
        agreementNotificationService.sendSignedConfirmation(booking);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/agreements/booking/{bookingId}/pdf")
    public ResponseEntity<byte[]> downloadAgreementPdf(@PathVariable Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking not found", HttpStatus.NOT_FOUND));
        RentalAgreement agreement = agreementRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Agreement not found", HttpStatus.NOT_FOUND));
        Customer customer = customerRepository.findById(booking.getCustomerId()).orElse(null);
        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId()).orElse(null);

        byte[] pdf = pdfGenerator.generateAgreementPdf(agreement, booking, customer, vehicle);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=agreement-" + booking.getBookingNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/invoices/rental/{rentalId}")
    public ResponseEntity<Invoice> getInvoiceByRental(@PathVariable Long rentalId) {
        Invoice invoice = invoiceRepository.findByRentalId(rentalId)
                .orElseThrow(() -> new BusinessRuleException("Invoice not found for rental", HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices/booking/{bookingId}")
    public ResponseEntity<Invoice> getInvoiceByBooking(@PathVariable Long bookingId) {
        Rental rental = rentalRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Rental not found for booking", HttpStatus.NOT_FOUND));
        Invoice invoice = invoiceRepository.findByRentalId(rental.getRentalId())
                .orElseThrow(() -> new BusinessRuleException("Invoice not generated yet", HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices/{invoiceId}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new BusinessRuleException("Invoice not found", HttpStatus.NOT_FOUND));
        Rental rental = rentalRepository.findById(invoice.getRentalId()).orElse(null);
        Booking booking = rental != null ? bookingRepository.findById(rental.getBookingId()).orElse(null) : null;
        Customer customer = booking != null ? customerRepository.findById(booking.getCustomerId()).orElse(null) : null;
        Vehicle vehicle = booking != null ? vehicleRepository.findById(booking.getVehicleId()).orElse(null) : null;

        byte[] pdf = pdfGenerator.generateInvoicePdf(invoice, booking, customer, vehicle);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + invoiceId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
