package com.driveeasy.crfms.module.booking.controller;

import com.driveeasy.crfms.module.booking.contract.IDriverDispatch;
import com.driveeasy.crfms.module.booking.contract.ITripExecution;
import com.driveeasy.crfms.module.booking.model.AssignmentStatus;
import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.booking.model.DriverAssignment;
import com.driveeasy.crfms.module.booking.model.Rental;
import com.driveeasy.crfms.module.booking.service.BookingService;
import com.driveeasy.crfms.module.booking.service.RentalService;
import com.driveeasy.crfms.module.payment.model.Invoice;
import com.driveeasy.crfms.module.payment.model.PaymentMethod;
import com.driveeasy.crfms.module.user.model.User;
import com.driveeasy.crfms.module.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final RentalService rentalService;
    private final IDriverDispatch driverDispatch;
    private final ITripExecution tripExecution;
    private final UserService userService;

    public BookingController(
            BookingService bookingService,
            RentalService rentalService,
            IDriverDispatch driverDispatch,
            ITripExecution tripExecution,
            UserService userService
    ) {
        this.bookingService = bookingService;
        this.rentalService = rentalService;
        this.driverDispatch = driverDispatch;
        this.tripExecution = tripExecution;
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication auth) {
        User user = userService.getByUsername(auth.getName());
        return ResponseEntity.ok(bookingService.getBookingsForCustomer(user.getUserId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<Booking> createBooking(@RequestBody Map<String, Object> payload, Authentication auth) {
        User current = userService.getByUsername(auth.getName());
        Long customerId = payload.get("customerId") != null
                ? Long.valueOf(payload.get("customerId").toString())
                : current.getUserId();
        Long vehicleId = Long.valueOf(payload.get("vehicleId").toString());
        LocalDate pickupDate = LocalDate.parse(payload.get("pickupDate").toString());
        LocalDate returnDate = LocalDate.parse(payload.get("returnDate").toString());
        Long pickupBranchId = payload.get("pickupBranchId") != null ? Long.valueOf(payload.get("pickupBranchId").toString()) : null;
        Long returnBranchId = payload.get("returnBranchId") != null ? Long.valueOf(payload.get("returnBranchId").toString()) : null;
        boolean withDriver = Boolean.parseBoolean(String.valueOf(payload.getOrDefault("withDriver", false)));
        PaymentMethod method = payload.get("paymentMethod") != null
                ? PaymentMethod.valueOf(payload.get("paymentMethod").toString())
                : PaymentMethod.CREDIT_CARD;

        return ResponseEntity.ok(bookingService.createBooking(
                customerId, vehicleId, pickupDate, returnDate, pickupBranchId, returnBranchId, withDriver, method
        ));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }

    @GetMapping("/rentals")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<List<Rental>> getAllRentals(@RequestParam(required = false) Boolean activeOnly) {
        if (Boolean.TRUE.equals(activeOnly)) {
            return ResponseEntity.ok(rentalService.getActiveRentals());
        }
        return ResponseEntity.ok(rentalService.getAllRentals());
    }

    @GetMapping("/{bookingId}/rental")
    public ResponseEntity<Rental> getRentalByBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(rentalService.getRentalByBooking(bookingId));
    }

    @PostMapping("/{bookingId}/pickup")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<Rental> processPickup(@PathVariable Long bookingId, @RequestBody Map<String, Object> body) {
        double odometer = Double.parseDouble(body.getOrDefault("odometer", 0).toString());
        double fuelLevel = Double.parseDouble(body.getOrDefault("fuelLevel", 100).toString());
        String checklistJson = (String) body.get("checklistJson");
        String photoUrls = (String) body.get("photoUrls");
        return ResponseEntity.ok(rentalService.processPickupInspection(bookingId, odometer, fuelLevel, checklistJson, photoUrls));
    }

    @PostMapping("/rentals/{rentalId}/return")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<Invoice> processReturn(@PathVariable Long rentalId, @RequestBody Map<String, Object> body) {
        LocalDateTime actualReturnTime = body.get("actualReturnTime") != null && !body.get("actualReturnTime").toString().isBlank()
                ? LocalDateTime.parse(body.get("actualReturnTime").toString())
                : LocalDateTime.now();
        double odometer = Double.parseDouble(body.getOrDefault("odometer", 0).toString());
        double fuelLevel = Double.parseDouble(body.getOrDefault("fuelLevel", 100).toString());
        String checklistJson = (String) body.get("checklistJson");
        String photoUrls = (String) body.get("photoUrls");
        String damageNotes = (String) body.get("damageNotes");
        double repairCostEstimate = Double.parseDouble(body.getOrDefault("repairCostEstimate", 0).toString());
        int tollPlazasPassed = Integer.parseInt(body.getOrDefault("tollPlazasPassed", 0).toString());
        double tollReceiptTotal = Double.parseDouble(body.getOrDefault("tollReceiptTotal", 0).toString());

        return ResponseEntity.ok(rentalService.processReturnInspection(
                rentalId, actualReturnTime, odometer, fuelLevel, checklistJson, photoUrls,
                damageNotes, repairCostEstimate, tollPlazasPassed, tollReceiptTotal
        ));
    }

    @GetMapping("/chauffeur")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<List<Booking>> getChauffeurBookings() {
        return ResponseEntity.ok(bookingService.getChauffeurBookings());
    }

    @GetMapping("/assignments")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<List<DriverAssignment>> getAllAssignments() {
        return ResponseEntity.ok(driverDispatch.getAllAssignments());
    }

    @PostMapping("/{bookingId}/assign-driver")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<DriverAssignment> assignDriver(@PathVariable Long bookingId, @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(driverDispatch.assignDriver(bookingId, body.get("driverId")));
    }

    @GetMapping("/driver/my-trips")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<DriverAssignment>> getMyTrips(Authentication auth) {
        User driver = userService.getByUsername(auth.getName());
        return ResponseEntity.ok(tripExecution.getTripsForDriver(driver.getUserId()));
    }

    @PatchMapping("/driver/trips/{assignmentId}/status")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverAssignment> updateTripStatus(
            @PathVariable Long assignmentId,
            @RequestBody Map<String, String> body,
            Authentication auth
    ) {
        User driver = userService.getByUsername(auth.getName());
        AssignmentStatus status = AssignmentStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(tripExecution.updateTripStatus(assignmentId, driver.getUserId(), status));
    }
}
