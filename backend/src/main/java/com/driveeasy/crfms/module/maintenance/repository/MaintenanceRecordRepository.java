package com.driveeasy.crfms.module.maintenance.repository;

import com.driveeasy.crfms.module.maintenance.model.MaintenanceRecord;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {
    List<MaintenanceRecord> findByVehicleId(Long vehicleId);
    List<MaintenanceRecord> findByStatusIn(List<MaintenanceStatus> statuses);
}
