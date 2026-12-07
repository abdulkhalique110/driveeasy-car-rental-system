package com.driveeasy.crfms.module.booking.repository;

import com.driveeasy.crfms.module.booking.model.Rental;
import com.driveeasy.crfms.module.booking.model.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    Optional<Rental> findByBookingId(Long bookingId);
    List<Rental> findByStatus(RentalStatus status);
}
