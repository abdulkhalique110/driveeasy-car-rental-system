package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "driver_allowance_charges")
@PrimaryKeyJoinColumn(name = "charge_id")
public class DriverAllowanceCharge extends Charge {

    private int days;
    private double dailyDriverRate = 2500.0;
    private boolean withDriver;

    public DriverAllowanceCharge() {}

    public DriverAllowanceCharge(Long rentalId, int days, boolean withDriver) {
        this.rentalId = rentalId;
        this.days = days;
        this.withDriver = withDriver;
        this.description = "Chauffeur daily allowance (" + days + " day(s))";
    }

    @Override
    public double calculate() {
        this.calculatedAmount = withDriver ? Math.round(Math.max(1, days) * dailyDriverRate * 100.0) / 100.0 : 0.0;
        this.calculatedAt = LocalDateTime.now();
        return this.calculatedAmount;
    }

    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }
    public double getDailyDriverRate() { return dailyDriverRate; }
    public void setDailyDriverRate(double dailyDriverRate) { this.dailyDriverRate = dailyDriverRate; }
    public boolean isWithDriver() { return withDriver; }
    public void setWithDriver(boolean withDriver) { this.withDriver = withDriver; }
}
