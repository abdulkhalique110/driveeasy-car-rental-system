package com.driveeasy.crfms.module.payment.repository;

import com.driveeasy.crfms.module.payment.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBookingId(Long bookingId);
    List<Payment> findByInvoiceId(Long invoiceId);
}
