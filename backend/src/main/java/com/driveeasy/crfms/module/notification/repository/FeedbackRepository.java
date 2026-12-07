package com.driveeasy.crfms.module.notification.repository;

import com.driveeasy.crfms.module.notification.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByCustomerId(Long customerId);
    List<Feedback> findByRentalId(Long rentalId);
}
