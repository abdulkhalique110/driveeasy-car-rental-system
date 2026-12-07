package com.driveeasy.crfms.module.booking.repository;

import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.booking.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerIdOrderByBookingIdDesc(Long customerId);
    List<Booking> findByStatus(BookingStatus status);
    List<Booking> findByWithDriverTrueAndStatusIn(List<BookingStatus> statuses);

    @Query("SELECT b FROM Booking b WHERE b.vehicleId = :vehicleId " +
           "AND b.status IN (com.driveeasy.crfms.module.booking.model.BookingStatus.CONFIRMED, " +
           "com.driveeasy.crfms.module.booking.model.BookingStatus.ACTIVE) " +
           "AND b.pickupDate < :returnDate AND b.returnDate > :pickupDate")
    List<Booking> findOverlappingBookings(
            @Param("vehicleId") Long vehicleId,
            @Param("pickupDate") LocalDate pickupDate,
            @Param("returnDate") LocalDate returnDate
    );
}
