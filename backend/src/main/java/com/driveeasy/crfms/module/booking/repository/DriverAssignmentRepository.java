package com.driveeasy.crfms.module.booking.repository;

import com.driveeasy.crfms.module.booking.model.DriverAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverAssignmentRepository extends JpaRepository<DriverAssignment, Long> {
    Optional<DriverAssignment> findByBookingId(Long bookingId);
    List<DriverAssignment> findByDriverIdOrderByAssignedAtDesc(Long driverId);
}
