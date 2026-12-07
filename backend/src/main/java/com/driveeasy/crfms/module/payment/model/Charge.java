package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Open/Closed Principle (OCP):
 * Abstract polymorphic billing superclass. New surcharge types can be added
 * by subclassing Charge without modifying Invoice.calculateGrandTotal().
 */
@Entity
@Table(name = "charges")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Charge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long chargeId;

    protected Long rentalId;
    protected String description;
    protected double calculatedAmount;
    protected LocalDateTime calculatedAt = LocalDateTime.now();

    public Charge() {}

    public abstract double calculate();

    public String getChargeType() {
        return this.getClass().getSimpleName();
    }

    public Long getChargeId() { return chargeId; }
    public void setChargeId(Long chargeId) { this.chargeId = chargeId; }
    public Long getRentalId() { return rentalId; }
    public void setRentalId(Long rentalId) { this.rentalId = rentalId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getCalculatedAmount() { return calculatedAmount; }
    public void setCalculatedAmount(double calculatedAmount) { this.calculatedAmount = calculatedAmount; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}
