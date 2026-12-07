package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "toll_tax_charges")
@PrimaryKeyJoinColumn(name = "charge_id")
public class TollTaxCharge extends Charge {

    private int tollPlazasPassed;
    private double tollReceiptTotal;

    public TollTaxCharge() {}

    public TollTaxCharge(Long rentalId, int tollPlazasPassed, double tollReceiptTotal) {
        this.rentalId = rentalId;
        this.tollPlazasPassed = tollPlazasPassed;
        this.tollReceiptTotal = tollReceiptTotal;
        this.description = "Motorway/Highway Toll Tax (" + tollPlazasPassed + " plazas)";
    }

    @Override
    public double calculate() {
        this.calculatedAmount = Math.round(Math.max(0.0, tollReceiptTotal) * 100.0) / 100.0;
        this.calculatedAt = LocalDateTime.now();
        return this.calculatedAmount;
    }

    public int getTollPlazasPassed() { return tollPlazasPassed; }
    public void setTollPlazasPassed(int tollPlazasPassed) { this.tollPlazasPassed = tollPlazasPassed; }
    public double getTollReceiptTotal() { return tollReceiptTotal; }
    public void setTollReceiptTotal(double tollReceiptTotal) { this.tollReceiptTotal = tollReceiptTotal; }
}
