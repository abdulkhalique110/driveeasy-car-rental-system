package com.driveeasy.crfms.module.maintenance.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.maintenance.contract.IMaintenanceScheduling;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceRecord;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceStatus;
import com.driveeasy.crfms.module.maintenance.repository.MaintenanceRecordRepository;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.user.model.Role;
import com.driveeasy.crfms.module.user.repository.UserRepository;
import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.driveeasy.crfms.module.vehicle.model.VehicleStatus;
import com.driveeasy.crfms.module.vehicle.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MaintenanceService implements IMaintenanceScheduling {

    private final MaintenanceRecordRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final INotifier notifier;

    public MaintenanceService(
            MaintenanceRecordRepository maintenanceRepository,
            VehicleRepository vehicleRepository,
            UserRepository userRepository,
            INotifier notifier
    ) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.notifier = notifier;
    }

    @Override
    @Transactional
    public MaintenanceRecord scheduleMaintenance(MaintenanceRecord record) {
        Vehicle vehicle = vehicleRepository.findById(record.getVehicleId())
                .orElseThrow(() -> new BusinessRuleException("Vehicle not found", HttpStatus.NOT_FOUND));

        boolean isOverdue = (record.getDueDate() != null && record.getDueDate().isBefore(LocalDate.now()))
                || (record.getDueMileage() > 0 && vehicle.getMileage() >= record.getDueMileage());

        if (isOverdue) {
            record.setStatus(MaintenanceStatus.OVERDUE);
            vehicle.setStatus(VehicleStatus.UNDER_MAINTENANCE);
            vehicleRepository.save(vehicle);
            notifyManagers("Overdue Maintenance Alert",
                    "Vehicle " + vehicle.getRegistrationNo() + " (" + vehicle.getMake() + " " + vehicle.getModel() +
                            ") is OVERDUE for " + record.getType() + " and has been blocked from booking.");
        } else if (record.getStatus() == null) {
            record.setStatus(MaintenanceStatus.SCHEDULED);
        }

        return maintenanceRepository.save(record);
    }

    @Override
    @Transactional
    public MaintenanceRecord completeMaintenance(Long maintenanceId, double cost, String notes) {
        MaintenanceRecord record = maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new BusinessRuleException("Maintenance record not found", HttpStatus.NOT_FOUND));

        record.setStatus(MaintenanceStatus.COMPLETED);
        record.setCompletedDate(LocalDate.now());
        record.setCost(cost);
        if (notes != null && !notes.isBlank()) {
            record.setNotes(notes);
        }
        MaintenanceRecord saved = maintenanceRepository.save(record);

        Vehicle vehicle = vehicleRepository.findById(record.getVehicleId()).orElse(null);
        if (vehicle != null && vehicle.getStatus() == VehicleStatus.UNDER_MAINTENANCE
                && !isVehicleBlockedByMaintenance(vehicle.getVehicleId())) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        }

        return saved;
    }

    @Override
    public List<MaintenanceRecord> getAllMaintenanceRecords() {
        return maintenanceRepository.findAll();
    }

    @Override
    public List<MaintenanceRecord> getAlerts() {
        return maintenanceRepository.findByStatusIn(List.of(MaintenanceStatus.SCHEDULED, MaintenanceStatus.OVERDUE));
    }

    @Override
    public boolean isVehicleBlockedByMaintenance(Long vehicleId) {
        return maintenanceRepository.findByVehicleId(vehicleId).stream()
                .anyMatch(m -> m.getStatus() == MaintenanceStatus.OVERDUE);
    }

    private void notifyManagers(String title, String message) {
        userRepository.findByRole(Role.FLEET_MANAGER).forEach(u -> notifier.send(u.getUserId(), title, message, "MAINTENANCE_ALERT"));
        userRepository.findByRole(Role.ADMIN).forEach(u -> notifier.send(u.getUserId(), title, message, "MAINTENANCE_ALERT"));
    }
}
