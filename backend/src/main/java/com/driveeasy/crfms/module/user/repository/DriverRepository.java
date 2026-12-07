package com.driveeasy.crfms.module.user.repository;

import com.driveeasy.crfms.module.user.model.Driver;
import com.driveeasy.crfms.module.user.model.DriverAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    List<Driver> findByAvailability(DriverAvailability availability);
}
