package com.driveeasy.crfms.module.vehicle.model;

import com.driveeasy.crfms.module.vehicle.contract.SelfDrivable;
import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long vehicleId;

    @Column(unique = true, nullable = false)
    protected String registrationNo;

    protected String make;
    protected String model;
    protected int year;
    protected int seats;
    protected String fuelType;

    @Enumerated(EnumType.STRING)
    protected TransmissionType transmission;

    protected double mileage;
    protected double ratePerDay;

    @Enumerated(EnumType.STRING)
    protected VehicleStatus status = VehicleStatus.AVAILABLE;

    protected Long branchId;

    @Column(length = 1000)
    protected String imageUrl;

    public Vehicle() {}

    public abstract double calculateRent(int days, boolean withDriver);

    public String getCategory() {
        return this.getClass().getSimpleName();
    }

    public boolean isSelfDriveAllowed() {
        return this instanceof SelfDrivable;
    }

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }
    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public TransmissionType getTransmission() { return transmission; }
    public void setTransmission(TransmissionType transmission) { this.transmission = transmission; }
    public double getMileage() { return mileage; }
    public void setMileage(double mileage) { this.mileage = mileage; }
    public double getRatePerDay() { return ratePerDay; }
    public void setRatePerDay(double ratePerDay) { this.ratePerDay = ratePerDay; }
    public VehicleStatus getStatus() { return status; }
    public void setStatus(VehicleStatus status) { this.status = status; }
    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
