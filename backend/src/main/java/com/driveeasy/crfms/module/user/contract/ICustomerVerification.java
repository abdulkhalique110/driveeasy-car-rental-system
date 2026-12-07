package com.driveeasy.crfms.module.user.contract;

import com.driveeasy.crfms.module.user.model.Customer;

import java.util.List;

/**
 * Interface Segregation Principle (ISP):
 * Focused interface for BranchStaff customer verification and blacklisting operations.
 */
public interface ICustomerVerification {
    List<Customer> getPendingVerifications();
    List<Customer> getAllCustomers();
    Customer approveCustomer(Long customerId);
    Customer rejectCustomer(Long customerId, String reason);
    Customer setBlacklistStatus(Long customerId, boolean blacklisted, String reason);
}
