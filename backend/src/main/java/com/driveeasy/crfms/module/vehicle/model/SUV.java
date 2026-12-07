package com.driveeasy.crfms.module.vehicle.model;

import com.driveeasy.crfms.module.vehicle.contract.ChauffeurDriven;
import com.driveeasy.crfms.module.vehicle.contract.SelfDrivable;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "suv_vehicles")
@PrimaryKeyJoinColumn(name = "vehicle_id")
public class SUV extends Vehicle implements SelfDrivable, ChauffeurDriven {

    private String drivetrainType = "4WD";
    private double allTerrainSurcharge = 2500.0;

    public SUV() {}

    @Override
    public double calculateRent(int days, boolean withDriver) {
        double base = (ratePerDay * days) + allTerrainSurcharge;
        if (withDriver) {
            base += CHAUFFEUR_DAILY_RATE * days;
        }
        return Math.round(base * 100.0) / 100.0;
    }

    public String getDrivetrainType() { return drivetrainType; }
    public void setDrivetrainType(String drivetrainType) { this.drivetrainType = drivetrainType; }
    public double getAllTerrainSurcharge() { return allTerrainSurcharge; }
    public void setAllTerrainSurcharge(double allTerrainSurcharge) { this.allTerrainSurcharge = allTerrainSurcharge; }
}
