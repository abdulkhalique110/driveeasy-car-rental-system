package com.driveeasy.crfms.module.vehicle.model;

import com.driveeasy.crfms.module.vehicle.contract.ChauffeurDriven;
import com.driveeasy.crfms.module.vehicle.contract.SelfDrivable;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "economy_vehicles")
@PrimaryKeyJoinColumn(name = "vehicle_id")
public class Economy extends Vehicle implements SelfDrivable, ChauffeurDriven {

    private double fuelEfficiencyKmPerLitre = 18.5;
    private double ecoDiscountRate = 0.10;

    public Economy() {}

    @Override
    public double calculateRent(int days, boolean withDriver) {
        double base = ratePerDay * days;
        if (days >= 7) {
            base = base * (1.0 - ecoDiscountRate);
        }
        if (withDriver) {
            base += CHAUFFEUR_DAILY_RATE * days;
        }
        return Math.round(base * 100.0) / 100.0;
    }

    public double getFuelEfficiencyKmPerLitre() { return fuelEfficiencyKmPerLitre; }
    public void setFuelEfficiencyKmPerLitre(double fuelEfficiencyKmPerLitre) { this.fuelEfficiencyKmPerLitre = fuelEfficiencyKmPerLitre; }
    public double getEcoDiscountRate() { return ecoDiscountRate; }
    public void setEcoDiscountRate(double ecoDiscountRate) { this.ecoDiscountRate = ecoDiscountRate; }
}
