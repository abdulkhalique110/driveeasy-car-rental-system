package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "damage_charges")
@PrimaryKeyJoinColumn(name = "charge_id")
public class DamageCharge extends Charge {

    private String damageNotes;
    private double repairCostEstimate;
    private int inspectionPhotoCount;

    public DamageCharge() {}

    public DamageCharge(Long rentalId, String damageNotes, double repairCostEstimate, int inspectionPhotoCount) {
        this.rentalId = rentalId;
        this.damageNotes = damageNotes;
        this.repairCostEstimate = repairCostEstimate;
        this.inspectionPhotoCount = inspectionPhotoCount;
        this.description = "Vehicle damage repair estimate: " + (damageNotes != null ? damageNotes : "Reported at return");
    }

    @Override
    public double calculate() {
        this.calculatedAmount = Math.round(Math.max(0.0, repairCostEstimate) * 100.0) / 100.0;
        this.calculatedAt = LocalDateTime.now();
        return this.calculatedAmount;
    }

    public String getDamageNotes() { return damageNotes; }
    public void setDamageNotes(String damageNotes) { this.damageNotes = damageNotes; }
    public double getRepairCostEstimate() { return repairCostEstimate; }
    public void setRepairCostEstimate(double repairCostEstimate) { this.repairCostEstimate = repairCostEstimate; }
    public int getInspectionPhotoCount() { return inspectionPhotoCount; }
    public void setInspectionPhotoCount(int inspectionPhotoCount) { this.inspectionPhotoCount = inspectionPhotoCount; }
}
