package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "inter_branch_return_charges")
@PrimaryKeyJoinColumn(name = "charge_id")
public class InterBranchReturnCharge extends Charge {

    private Long pickupBranchId;
    private Long returnBranchId;
    private double interBranchFee = 3500.0;

    public InterBranchReturnCharge() {}

    public InterBranchReturnCharge(Long rentalId, Long pickupBranchId, Long returnBranchId) {
        this.rentalId = rentalId;
        this.pickupBranchId = pickupBranchId;
        this.returnBranchId = returnBranchId;
        this.description = "Inter-branch drop-off relocation fee";
    }

    @Override
    public double calculate() {
        if (pickupBranchId != null && returnBranchId != null && !pickupBranchId.equals(returnBranchId)) {
            this.calculatedAmount = interBranchFee;
        } else {
            this.calculatedAmount = 0.0;
        }
        this.calculatedAt = LocalDateTime.now();
        return this.calculatedAmount;
    }

    public Long getPickupBranchId() { return pickupBranchId; }
    public void setPickupBranchId(Long pickupBranchId) { this.pickupBranchId = pickupBranchId; }
    public Long getReturnBranchId() { return returnBranchId; }
    public void setReturnBranchId(Long returnBranchId) { this.returnBranchId = returnBranchId; }
    public double getInterBranchFee() { return interBranchFee; }
    public void setInterBranchFee(double interBranchFee) { this.interBranchFee = interBranchFee; }
}
