package com.driveeasy.crfms.module.payment.service;

import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

/**
 * Single Responsibility Principle (SRP):
 * Extracted from RentalAgreement to handle base rate, inter-branch fee, and security deposit calculation.
 */
@Service
public class BillingCalculator {

    public static final double DEFAULT_SECURITY_DEPOSIT = 15000.0;
    public static final double INTER_BRANCH_FEE = 3500.0;

    public int calculateDays(LocalDate pickupDate, LocalDate returnDate) {
        if (pickupDate == null || returnDate == null) return 1;
        long days = ChronoUnit.DAYS.between(pickupDate, returnDate);
        return (int) Math.max(1, days);
    }

    public Map<String, Object> calculateBookingEstimate(
            Vehicle vehicle,
            LocalDate pickupDate,
            LocalDate returnDate,
            Long pickupBranchId,
            Long returnBranchId,
            boolean withDriver
    ) {
        int days = calculateDays(pickupDate, returnDate);
        double rentalCost = vehicle.calculateRent(days, withDriver);
        boolean isInterBranch = pickupBranchId != null && returnBranchId != null && !pickupBranchId.equals(returnBranchId);
        double interBranchFee = isInterBranch ? INTER_BRANCH_FEE : 0.0;

        Map<String, Object> breakdown = new HashMap<>();
        breakdown.put("days", days);
        breakdown.put("rentalCost", rentalCost);
        breakdown.put("securityDeposit", DEFAULT_SECURITY_DEPOSIT);
        breakdown.put("interBranchFee", interBranchFee);
        breakdown.put("totalUpfrontPayable", rentalCost + DEFAULT_SECURITY_DEPOSIT);
        return breakdown;
    }
}
