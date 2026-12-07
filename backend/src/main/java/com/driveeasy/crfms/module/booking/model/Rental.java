package com.driveeasy.crfms.module.booking.model;

import com.driveeasy.crfms.module.payment.model.Charge;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rentals")
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rentalId;

    @Column(unique = true, nullable = false)
    private Long bookingId;

    private LocalDateTime actualPickupTime;
    private LocalDateTime actualReturnTime;
    private double pickupOdometer;
    private double returnOdometer;
    private double pickupFuelLevel;
    private double returnFuelLevel;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "rentalId", insertable = false, updatable = false)
    private List<Charge> charges = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private RentalStatus status = RentalStatus.ACTIVE;

    public Rental() {}

    public Long getRentalId() { return rentalId; }
    public void setRentalId(Long rentalId) { this.rentalId = rentalId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public LocalDateTime getActualPickupTime() { return actualPickupTime; }
    public void setActualPickupTime(LocalDateTime actualPickupTime) { this.actualPickupTime = actualPickupTime; }
    public LocalDateTime getActualReturnTime() { return actualReturnTime; }
    public void setActualReturnTime(LocalDateTime actualReturnTime) { this.actualReturnTime = actualReturnTime; }
    public double getPickupOdometer() { return pickupOdometer; }
    public void setPickupOdometer(double pickupOdometer) { this.pickupOdometer = pickupOdometer; }
    public double getReturnOdometer() { return returnOdometer; }
    public void setReturnOdometer(double returnOdometer) { this.returnOdometer = returnOdometer; }
    public double getPickupFuelLevel() { return pickupFuelLevel; }
    public void setPickupFuelLevel(double pickupFuelLevel) { this.pickupFuelLevel = pickupFuelLevel; }
    public double getReturnFuelLevel() { return returnFuelLevel; }
    public void setReturnFuelLevel(double returnFuelLevel) { this.returnFuelLevel = returnFuelLevel; }
    public List<Charge> getCharges() { return charges; }
    public void setCharges(List<Charge> charges) { this.charges = charges; }
    public RentalStatus getStatus() { return status; }
    public void setStatus(RentalStatus status) { this.status = status; }
}
