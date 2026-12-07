package com.driveeasy.crfms.module.maintenance.contract;

import com.driveeasy.crfms.module.maintenance.model.Inspection;
import java.util.List;

/**
 * Interface Segregation Principle (ISP):
 * Focused interface for BranchStaff vehicle pickup & return inspections.
 */
public interface IVehicleInspection {
    List<Inspection> getInspectionsForRental(Long rentalId);
    Inspection recordInspection(Inspection inspection);
}
