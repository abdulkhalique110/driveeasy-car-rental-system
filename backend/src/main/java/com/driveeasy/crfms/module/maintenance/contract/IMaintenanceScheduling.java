package com.driveeasy.crfms.module.maintenance.contract;

import com.driveeasy.crfms.module.maintenance.model.MaintenanceRecord;
import java.util.List;

/**
 * Interface Segregation Principle (ISP):
 * Focused interface for FleetManager maintenance scheduling & completion.
 */
public interface IMaintenanceScheduling {
    MaintenanceRecord scheduleMaintenance(MaintenanceRecord record);
    MaintenanceRecord completeMaintenance(Long maintenanceId, double cost, String notes);
    List<MaintenanceRecord> getAllMaintenanceRecords();
    List<MaintenanceRecord> getAlerts();
    boolean isVehicleBlockedByMaintenance(Long vehicleId);
}
