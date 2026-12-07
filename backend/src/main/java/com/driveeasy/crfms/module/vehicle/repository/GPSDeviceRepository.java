package com.driveeasy.crfms.module.vehicle.repository;

import com.driveeasy.crfms.module.vehicle.model.GPSDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GPSDeviceRepository extends JpaRepository<GPSDevice, Long> {
    Optional<GPSDevice> findByVehicleId(Long vehicleId);
}
