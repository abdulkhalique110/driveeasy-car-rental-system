package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "extra_mileage_charges")
@PrimaryKeyJoinColumn(name = "charge_id")
public class ExtraMileageCharge extends Charge {

    private double allowedKm;
    private double actualKmDriven;
    private double ratePerExtraKm = 25.0;

    public ExtraMileageCharge() {}

    public ExtraMileageCharge(Long rentalId, int days, double actualKmDriven) {
        this.rentalId = rentalId;
        this.allowedKm = 200.0 * Math.max(1, days);
        this.actualKmDriven = actualKmDriven;
        this.description = "Extra mileage charge (25 PKR/km over " + (int) this.allowedKm + " km)";
    }

    @Override
    public double calculate() {
        double extraKm = Math.max(0.0, actualKmDriven - allowedKm);
        this.calculatedAmount = Math.round(extraKm * ratePerExtraKm * 100.0) / 100.0;
        this.calculatedAt = LocalDateTime.now();
        return this.calculatedAmount;
    }

    public double getAllowedKm() { return allowedKm; }
    public void setAllowedKm(double allowedKm) { this.allowedKm = allowedKm; }
    public double getActualKmDriven() { return actualKmDriven; }
    public void setActualKmDriven(double actualKmDriven) { this.actualKmDriven = actualKmDriven; }
    public double getRatePerExtraKm() { return ratePerExtraKm; }
    public void setRatePerExtraKm(double ratePerExtraKm) { this.ratePerExtraKm = ratePerExtraKm; }
}
