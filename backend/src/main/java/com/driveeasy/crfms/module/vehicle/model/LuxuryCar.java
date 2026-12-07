package com.driveeasy.crfms.module.vehicle.model;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.vehicle.contract.ChauffeurDriven;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "luxury_vehicles")
@PrimaryKeyJoinColumn(name = "vehicle_id")
public class LuxuryCar extends Vehicle implements ChauffeurDriven {

    private double luxuryRateMultiplier = 1.50;
    private double vipConciergeRate = 5000.0;
    private double assetProtectionWaiverDaily = 2000.0;

    public LuxuryCar() {}

    @Override
    public double calculateRent(int days, boolean withDriver) {
        if (!withDriver) {
            throw new BusinessRuleException("LuxuryCar is strictly Chauffeur-Driven only and cannot be booked self-drive.");
        }
        double base = (ratePerDay * luxuryRateMultiplier * days)
                + (vipConciergeRate * days)
                + (assetProtectionWaiverDaily * days)
                + (CHAUFFEUR_DAILY_RATE * days);
        return Math.round(base * 100.0) / 100.0;
    }

    public double getLuxuryRateMultiplier() { return luxuryRateMultiplier; }
    public void setLuxuryRateMultiplier(double luxuryRateMultiplier) { this.luxuryRateMultiplier = luxuryRateMultiplier; }
    public double getVipConciergeRate() { return vipConciergeRate; }
    public void setVipConciergeRate(double vipConciergeRate) { this.vipConciergeRate = vipConciergeRate; }
    public double getAssetProtectionWaiverDaily() { return assetProtectionWaiverDaily; }
    public void setAssetProtectionWaiverDaily(double assetProtectionWaiverDaily) { this.assetProtectionWaiverDaily = assetProtectionWaiverDaily; }
}
