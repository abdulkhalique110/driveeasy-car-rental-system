package com.driveeasy.crfms.module.vehicle.model;

import com.driveeasy.crfms.module.vehicle.contract.ChauffeurDriven;
import com.driveeasy.crfms.module.vehicle.contract.SelfDrivable;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "sedan_vehicles")
@PrimaryKeyJoinColumn(name = "vehicle_id")
public class Sedan extends Vehicle implements SelfDrivable, ChauffeurDriven {

    private int trunkCapacityLitres = 450;
    private double executiveComfortFee = 1500.0;

    public Sedan() {}

    @Override
    public double calculateRent(int days, boolean withDriver) {
        double base = (ratePerDay * days) + executiveComfortFee;
        if (withDriver) {
            base += CHAUFFEUR_DAILY_RATE * days;
        }
        return Math.round(base * 100.0) / 100.0;
    }

    public int getTrunkCapacityLitres() { return trunkCapacityLitres; }
    public void setTrunkCapacityLitres(int trunkCapacityLitres) { this.trunkCapacityLitres = trunkCapacityLitres; }
    public double getExecutiveComfortFee() { return executiveComfortFee; }
    public void setExecutiveComfortFee(double executiveComfortFee) { this.executiveComfortFee = executiveComfortFee; }
}
