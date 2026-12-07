package com.driveeasy.crfms.module.maintenance.service;

import com.driveeasy.crfms.module.maintenance.contract.IVehicleInspection;
import com.driveeasy.crfms.module.maintenance.model.Inspection;
import com.driveeasy.crfms.module.maintenance.repository.InspectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InspectionService implements IVehicleInspection {

    private final InspectionRepository inspectionRepository;

    public InspectionService(InspectionRepository inspectionRepository) {
        this.inspectionRepository = inspectionRepository;
    }

    @Override
    public List<Inspection> getInspectionsForRental(Long rentalId) {
        return inspectionRepository.findByRentalId(rentalId);
    }

    @Override
    public Inspection recordInspection(Inspection inspection) {
        return inspectionRepository.save(inspection);
    }
}
