package com.driveeasy.crfms.module.vehicle.model;

import com.driveeasy.crfms.module.vehicle.contract.ChauffeurDriven;
import com.driveeasy.crfms.module.vehicle.contract.SelfDrivable;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "van_vehicles")
@PrimaryKeyJoinColumn(name = "vehicle_id")
public class Van extends Vehicle implements SelfDrivable, ChauffeurDriven {

    private double maxPayloadCapacityKg = 1200.0;
    private double commercialSurcharge = 3000.0;

    public Van() {}

    @Override
    public double calculateRent(int days, boolean withDriver) {
        double base = (ratePerDay * days) + commercialSurcharge;
        if (withDriver) {
            base += CHAUFFEUR_DAILY_RATE * days;
        }
        return Math.round(base * 100.0) / 100.0;
    }

    public double getMaxPayloadCapacityKg() { return maxPayloadCapacityKg; }
    public void setMaxPayloadCapacityKg(double maxPayloadCapacityKg) { this.maxPayloadCapacityKg = maxPayloadCapacityKg; }
    public double getCommercialSurcharge() { return commercialSurcharge; }
    public void setCommercialSurcharge(double commercialSurcharge) { this.commercialSurcharge = commercialSurcharge; }
}
