package com.driveeasy.crfms.module.maintenance.controller;

import com.driveeasy.crfms.module.maintenance.contract.IMaintenanceScheduling;
import com.driveeasy.crfms.module.maintenance.contract.IVehicleInspection;
import com.driveeasy.crfms.module.maintenance.model.Inspection;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final IMaintenanceScheduling maintenanceService;
    private final IVehicleInspection inspectionService;

    public MaintenanceController(IMaintenanceScheduling maintenanceService, IVehicleInspection inspectionService) {
        this.maintenanceService = maintenanceService;
        this.inspectionService = inspectionService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN', 'BRANCH_STAFF')")
    public ResponseEntity<List<MaintenanceRecord>> getAllMaintenance() {
        return ResponseEntity.ok(maintenanceService.getAllMaintenanceRecords());
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN', 'BRANCH_STAFF')")
    public ResponseEntity<List<MaintenanceRecord>> getAlerts() {
        return ResponseEntity.ok(maintenanceService.getAlerts());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<MaintenanceRecord> scheduleMaintenance(@RequestBody MaintenanceRecord record) {
        return ResponseEntity.ok(maintenanceService.scheduleMaintenance(record));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<MaintenanceRecord> completeMaintenance(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        double cost = Double.parseDouble(body.getOrDefault("cost", 0).toString());
        String notes = (String) body.get("notes");
        return ResponseEntity.ok(maintenanceService.completeMaintenance(id, cost, notes));
    }

    @GetMapping("/inspections/rental/{rentalId}")
    public ResponseEntity<List<Inspection>> getInspections(@PathVariable Long rentalId) {
        return ResponseEntity.ok(inspectionService.getInspectionsForRental(rentalId));
    }
}
