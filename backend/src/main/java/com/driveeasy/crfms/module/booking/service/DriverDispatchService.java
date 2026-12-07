package com.driveeasy.crfms.module.booking.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.booking.contract.IDriverDispatch;
import com.driveeasy.crfms.module.booking.contract.ITripExecution;
import com.driveeasy.crfms.module.booking.model.AssignmentStatus;
import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.booking.model.DriverAssignment;
import com.driveeasy.crfms.module.booking.repository.BookingRepository;
import com.driveeasy.crfms.module.booking.repository.DriverAssignmentRepository;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.user.model.Driver;
import com.driveeasy.crfms.module.user.model.DriverAvailability;
import com.driveeasy.crfms.module.user.repository.DriverRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ISP + DIP:
 * Implements both IDriverDispatch (for FleetManager) and ITripExecution (for Driver).
 */
@Service
public class DriverDispatchService implements IDriverDispatch, ITripExecution {

    private final DriverAssignmentRepository assignmentRepository;
    private final BookingRepository bookingRepository;
    private final DriverRepository driverRepository;
    private final INotifier notifier;

    public DriverDispatchService(
            DriverAssignmentRepository assignmentRepository,
            BookingRepository bookingRepository,
            DriverRepository driverRepository,
            INotifier notifier
    ) {
        this.assignmentRepository = assignmentRepository;
        this.bookingRepository = bookingRepository;
        this.driverRepository = driverRepository;
        this.notifier = notifier;
    }

    @Override
    @Transactional
    public DriverAssignment assignDriver(Long bookingId, Long driverId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessRuleException("Booking not found", HttpStatus.NOT_FOUND));
        if (!booking.isWithDriver()) {
            throw new BusinessRuleException("This booking is Self-Drive and does not require a driver.");
        }

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new BusinessRuleException("Driver not found", HttpStatus.NOT_FOUND));
        if (driver.getAvailability() != DriverAvailability.AVAILABLE) {
            throw new BusinessRuleException("Driver is currently not AVAILABLE.");
        }

        DriverAssignment assignment = assignmentRepository.findByBookingId(bookingId)
                .orElse(new DriverAssignment());
        assignment.setBookingId(bookingId);
        assignment.setDriverId(driverId);
        assignment.setAssignedAt(LocalDateTime.now());
        assignment.setStatus(AssignmentStatus.ASSIGNED);
        DriverAssignment saved = assignmentRepository.save(assignment);

        driver.setAvailability(DriverAvailability.ON_TRIP);
        driverRepository.save(driver);

        notifier.send(driverId, "New Chauffeur Assignment",
                "You have been assigned to Booking #" + booking.getBookingNumber() +
                        " (" + booking.getPickupDate() + " to " + booking.getReturnDate() + ").",
                "DRIVER_ASSIGNED");
        notifier.send(booking.getCustomerId(), "Chauffeur Assigned",
                "Driver " + driver.getFullName() + " (" + driver.getPhone() + ") has been assigned to Booking #" +
                        booking.getBookingNumber() + ".",
                "DRIVER_ASSIGNED");

        return saved;
    }

    @Override
    public List<DriverAssignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    @Override
    public List<DriverAssignment> getTripsForDriver(Long driverId) {
        return assignmentRepository.findByDriverIdOrderByAssignedAtDesc(driverId);
    }

    @Override
    @Transactional
    public DriverAssignment updateTripStatus(Long assignmentId, Long driverId, AssignmentStatus status) {
        DriverAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new BusinessRuleException("Assignment not found", HttpStatus.NOT_FOUND));
        if (!assignment.getDriverId().equals(driverId)) {
            throw new BusinessRuleException("You are not assigned to this trip", HttpStatus.FORBIDDEN);
        }

        assignment.setStatus(status);
        DriverAssignment saved = assignmentRepository.save(assignment);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new BusinessRuleException("Driver not found", HttpStatus.NOT_FOUND));

        if (status == AssignmentStatus.COMPLETED) {
            driver.setAvailability(DriverAvailability.AVAILABLE);
            driver.setTripCount(driver.getTripCount() + 1);
            driverRepository.save(driver);
        } else {
            driver.setAvailability(DriverAvailability.ON_TRIP);
            driverRepository.save(driver);
        }

        return saved;
    }
}
