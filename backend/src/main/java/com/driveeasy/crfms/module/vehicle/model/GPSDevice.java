package com.driveeasy.crfms.module.vehicle.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gps_devices")
public class GPSDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long deviceId;

    @Column(unique = true, nullable = false)
    private Long vehicleId;

    private double lastLatitude;
    private double lastLongitude;
    private double speedKmH;
    private LocalDateTime lastUpdated;

    @Column(columnDefinition = "TEXT")
    private String routeHistoryJson;

    public GPSDevice() {}

    public GPSDevice(Long vehicleId, double lastLatitude, double lastLongitude, double speedKmH) {
        this.vehicleId = vehicleId;
        this.lastLatitude = lastLatitude;
        this.lastLongitude = lastLongitude;
        this.speedKmH = speedKmH;
        this.lastUpdated = LocalDateTime.now();
        this.routeHistoryJson = "[{\"lat\":" + lastLatitude + ",\"lng\":" + lastLongitude + "}]";
    }

    public Long getDeviceId() { return deviceId; }
    public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public double getLastLatitude() { return lastLatitude; }
    public void setLastLatitude(double lastLatitude) { this.lastLatitude = lastLatitude; }
    public double getLastLongitude() { return lastLongitude; }
    public void setLastLongitude(double lastLongitude) { this.lastLongitude = lastLongitude; }
    public double getSpeedKmH() { return speedKmH; }
    public void setSpeedKmH(double speedKmH) { this.speedKmH = speedKmH; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    public String getRouteHistoryJson() { return routeHistoryJson; }
    public void setRouteHistoryJson(String routeHistoryJson) { this.routeHistoryJson = routeHistoryJson; }
}
