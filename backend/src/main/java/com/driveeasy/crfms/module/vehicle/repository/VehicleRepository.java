package com.driveeasy.crfms.module.vehicle.repository;

import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.driveeasy.crfms.module.vehicle.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByBranchId(Long branchId);
    List<Vehicle> findByStatus(VehicleStatus status);
    boolean existsByRegistrationNo(String registrationNo);
}
