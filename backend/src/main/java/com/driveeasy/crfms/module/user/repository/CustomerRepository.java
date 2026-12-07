package com.driveeasy.crfms.module.user.repository;

import com.driveeasy.crfms.module.user.model.Customer;
import com.driveeasy.crfms.module.user.model.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByVerificationStatus(VerificationStatus status);
    List<Customer> findByIsBlacklistedTrue();
}
