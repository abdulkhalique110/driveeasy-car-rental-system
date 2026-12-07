package com.driveeasy.crfms.module.user.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.user.contract.ICustomerVerification;
import com.driveeasy.crfms.module.user.model.Customer;
import com.driveeasy.crfms.module.user.model.VerificationStatus;
import com.driveeasy.crfms.module.user.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ISP + DIP:
 * Implements focused ICustomerVerification interface and notifies customers via INotifier.
 */
@Service
public class CustomerVerificationService implements ICustomerVerification {

    private final CustomerRepository customerRepository;
    private final INotifier notifier;

    public CustomerVerificationService(CustomerRepository customerRepository, INotifier notifier) {
        this.customerRepository = customerRepository;
        this.notifier = notifier;
    }

    @Override
    public List<Customer> getPendingVerifications() {
        return customerRepository.findByVerificationStatus(VerificationStatus.PENDING);
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public Customer approveCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessRuleException("Customer not found", HttpStatus.NOT_FOUND));
        customer.setVerificationStatus(VerificationStatus.APPROVED);
        customer.setRejectionReason(null);
        Customer saved = customerRepository.save(customer);
        notifier.send(customerId, "Account Verified",
                "Your CNIC and Driving License have been approved by DriveEasy staff. You may now book vehicles.",
                "VERIFICATION");
        return saved;
    }

    @Override
    public Customer rejectCustomer(Long customerId, String reason) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessRuleException("Customer not found", HttpStatus.NOT_FOUND));
        customer.setVerificationStatus(VerificationStatus.REJECTED);
        customer.setRejectionReason(reason);
        Customer saved = customerRepository.save(customer);
        notifier.send(customerId, "Verification Rejected",
                "Your document verification was rejected: " + (reason != null ? reason : "Invalid documents"),
                "VERIFICATION");
        return saved;
    }

    @Override
    public Customer setBlacklistStatus(Long customerId, boolean blacklisted, String reason) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessRuleException("Customer not found", HttpStatus.NOT_FOUND));
        customer.setBlacklisted(blacklisted);
        customer.setBlacklistReason(blacklisted ? reason : null);
        Customer saved = customerRepository.save(customer);
        notifier.send(customerId,
                blacklisted ? "Account Suspended" : "Account Reinstated",
                blacklisted
                        ? "Your account has been blacklisted. Reason: " + (reason != null ? reason : "Policy violation")
                        : "Your account blacklist restriction has been lifted.",
                "ACCOUNT");
        return saved;
    }
}
