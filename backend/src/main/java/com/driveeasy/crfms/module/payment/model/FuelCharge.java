package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "fuel_charges")
@PrimaryKeyJoinColumn(name = "charge_id")
public class FuelCharge extends Charge {

    private double pickupFuelLevel;
    private double returnFuelLevel;
    private double fuelRatePerLitre = 280.0;
    private double tankCapacityLitres = 50.0;

    public FuelCharge() {}

    public FuelCharge(Long rentalId, double pickupFuelLevel, double returnFuelLevel) {
        this.rentalId = rentalId;
        this.pickupFuelLevel = pickupFuelLevel;
        this.returnFuelLevel = returnFuelLevel;
        this.description = "Fuel deficit surcharge (280 PKR/litre)";
    }

    @Override
    public double calculate() {
        double deficitPercent = Math.max(0.0, pickupFuelLevel - returnFuelLevel);
        double litresShort = (deficitPercent / 100.0) * tankCapacityLitres;
        this.calculatedAmount = Math.round(litresShort * fuelRatePerLitre * 100.0) / 100.0;
        this.calculatedAt = LocalDateTime.now();
        return this.calculatedAmount;
    }

    public double getPickupFuelLevel() { return pickupFuelLevel; }
    public void setPickupFuelLevel(double pickupFuelLevel) { this.pickupFuelLevel = pickupFuelLevel; }
    public double getReturnFuelLevel() { return returnFuelLevel; }
    public void setReturnFuelLevel(double returnFuelLevel) { this.returnFuelLevel = returnFuelLevel; }
    public double getFuelRatePerLitre() { return fuelRatePerLitre; }
    public void setFuelRatePerLitre(double fuelRatePerLitre) { this.fuelRatePerLitre = fuelRatePerLitre; }
    public double getTankCapacityLitres() { return tankCapacityLitres; }
    public void setTankCapacityLitres(double tankCapacityLitres) { this.tankCapacityLitres = tankCapacityLitres; }
}
