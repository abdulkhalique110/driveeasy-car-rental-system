package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "late_return_charges")
@PrimaryKeyJoinColumn(name = "charge_id")
public class LateReturnCharge extends Charge {

    private LocalDateTime agreedReturnTime;
    private LocalDateTime actualReturnTime;
    private int gracePeriodMinutes = 30;
    private double hourlyRate = 500.0;

    public LateReturnCharge() {}

    public LateReturnCharge(Long rentalId, LocalDateTime agreedReturnTime, LocalDateTime actualReturnTime) {
        this.rentalId = rentalId;
        this.agreedReturnTime = agreedReturnTime;
        this.actualReturnTime = actualReturnTime;
        this.description = "Late return fee (500 PKR/hr after 30 min grace)";
    }

    @Override
    public double calculate() {
        if (agreedReturnTime == null || actualReturnTime == null || !actualReturnTime.isAfter(agreedReturnTime)) {
            this.calculatedAmount = 0.0;
            return 0.0;
        }
        long lateMinutes = Duration.between(agreedReturnTime, actualReturnTime).toMinutes();
        if (lateMinutes <= gracePeriodMinutes) {
            this.calculatedAmount = 0.0;
            return 0.0;
        }
        long billableMinutes = lateMinutes - gracePeriodMinutes;
        long hours = (long) Math.ceil(billableMinutes / 60.0);
        this.calculatedAmount = Math.round(hours * hourlyRate * 100.0) / 100.0;
        this.calculatedAt = LocalDateTime.now();
        return this.calculatedAmount;
    }

    public LocalDateTime getAgreedReturnTime() { return agreedReturnTime; }
    public void setAgreedReturnTime(LocalDateTime agreedReturnTime) { this.agreedReturnTime = agreedReturnTime; }
    public LocalDateTime getActualReturnTime() { return actualReturnTime; }
    public void setActualReturnTime(LocalDateTime actualReturnTime) { this.actualReturnTime = actualReturnTime; }
    public int getGracePeriodMinutes() { return gracePeriodMinutes; }
    public void setGracePeriodMinutes(int gracePeriodMinutes) { this.gracePeriodMinutes = gracePeriodMinutes; }
    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
}
