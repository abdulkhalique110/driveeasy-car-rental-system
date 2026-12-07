package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Open/Closed Principle (OCP):
 * Invoice.calculateGrandTotal() iterates List<Charge> polymorphically calling charge.calculate()
 * with ZERO if/else or switch statements on Charge subtypes.
 */
@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long invoiceId;

    @Column(unique = true, nullable = false)
    private Long rentalId;

    private double baseRentalCost;
    private double totalChargesAmount;
    private double securityDepositApplied = 15000.0;
    private double netPayable; // Negative = refund owed to customer; Positive = additional balance due

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id")
    private List<Charge> charges = new ArrayList<>();

    private String status = "SETTLED";
    private LocalDateTime generatedAt = LocalDateTime.now();

    public Invoice() {}

    public double calculateGrandTotal() {
        double sum = 0.0;
        if (charges != null) {
            for (Charge charge : charges) {
                sum += charge.calculate();
            }
        }
        this.totalChargesAmount = Math.round(sum * 100.0) / 100.0;
        this.netPayable = Math.round((this.totalChargesAmount - this.securityDepositApplied) * 100.0) / 100.0;
        return this.totalChargesAmount;
    }

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }
    public Long getRentalId() { return rentalId; }
    public void setRentalId(Long rentalId) { this.rentalId = rentalId; }
    public double getBaseRentalCost() { return baseRentalCost; }
    public void setBaseRentalCost(double baseRentalCost) { this.baseRentalCost = baseRentalCost; }
    public double getTotalChargesAmount() { return totalChargesAmount; }
    public void setTotalChargesAmount(double totalChargesAmount) { this.totalChargesAmount = totalChargesAmount; }
    public double getSecurityDepositApplied() { return securityDepositApplied; }
    public void setSecurityDepositApplied(double securityDepositApplied) { this.securityDepositApplied = securityDepositApplied; }
    public double getNetPayable() { return netPayable; }
    public void setNetPayable(double netPayable) { this.netPayable = netPayable; }
    public List<Charge> getCharges() { return charges; }
    public void setCharges(List<Charge> charges) { this.charges = charges; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
