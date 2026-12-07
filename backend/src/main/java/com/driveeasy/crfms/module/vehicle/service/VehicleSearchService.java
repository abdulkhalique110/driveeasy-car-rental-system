package com.driveeasy.crfms.module.vehicle.service;

import com.driveeasy.crfms.config.FileStorageService;
import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.booking.repository.BookingRepository;
import com.driveeasy.crfms.module.branch.model.Branch;
import com.driveeasy.crfms.module.branch.repository.BranchRepository;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceRecord;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceStatus;
import com.driveeasy.crfms.module.maintenance.repository.MaintenanceRecordRepository;
import com.driveeasy.crfms.module.vehicle.model.*;
import com.driveeasy.crfms.module.vehicle.repository.GPSDeviceRepository;
import com.driveeasy.crfms.module.vehicle.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class VehicleSearchService {

    private final VehicleRepository vehicleRepository;
    private final BranchRepository branchRepository;
    private final BookingRepository bookingRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final GPSDeviceRepository gpsDeviceRepository;
    private final FileStorageService fileStorageService;

    public VehicleSearchService(
            VehicleRepository vehicleRepository,
            BranchRepository branchRepository,
            BookingRepository bookingRepository,
            MaintenanceRecordRepository maintenanceRecordRepository,
            GPSDeviceRepository gpsDeviceRepository,
            FileStorageService fileStorageService
    ) {
        this.vehicleRepository = vehicleRepository;
        this.branchRepository = branchRepository;
        this.bookingRepository = bookingRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.gpsDeviceRepository = gpsDeviceRepository;
        this.fileStorageService = fileStorageService;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public Vehicle getVehicleById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Vehicle not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    public List<Vehicle> searchAvailableVehicles(
            String city,
            Long branchId,
            LocalDate pickupDate,
            LocalDate returnDate,
            String category,
            Double maxPrice,
            TransmissionType transmission
    ) {
        Set<Long> cityBranchIds = null;
        if (city != null && !city.isBlank()) {
            cityBranchIds = branchRepository.findByCityIgnoreCase(city.trim())
                    .stream().map(Branch::getBranchId).collect(Collectors.toSet());
        }

        Set<Long> overdueMaintenanceVehicleIds = maintenanceRecordRepository
                .findByStatusIn(List.of(MaintenanceStatus.OVERDUE))
                .stream().map(MaintenanceRecord::getVehicleId).collect(Collectors.toSet());

        final Set<Long> allowedCityBranches = cityBranchIds;

        return vehicleRepository.findAll().stream()
                .filter(v -> v.getStatus() != VehicleStatus.UNDER_MAINTENANCE && v.getStatus() != VehicleStatus.DEACTIVATED)
                .filter(v -> !overdueMaintenanceVehicleIds.contains(v.getVehicleId()))
                .filter(v -> branchId == null || branchId.equals(v.getBranchId()))
                .filter(v -> allowedCityBranches == null || allowedCityBranches.contains(v.getBranchId()))
                .filter(v -> category == null || category.isBlank() || v.getCategory().equalsIgnoreCase(category.trim()))
                .filter(v -> maxPrice == null || v.getRatePerDay() <= maxPrice)
                .filter(v -> transmission == null || v.getTransmission() == transmission)
                .filter(v -> {
                    if (pickupDate != null && returnDate != null) {
                        return bookingRepository.findOverlappingBookings(v.getVehicleId(), pickupDate, returnDate).isEmpty();
                    }
                    return v.getStatus() == VehicleStatus.AVAILABLE;
                })
                .collect(Collectors.toList());
    }

    public Vehicle createVehicle(Map<String, Object> payload, MultipartFile imageFile) {
        String regNo = (String) payload.get("registrationNo");
        if (regNo == null || regNo.isBlank()) {
            throw new BusinessRuleException("Registration number is required");
        }
        if (vehicleRepository.existsByRegistrationNo(regNo.trim())) {
            throw new BusinessRuleException("Vehicle with registration number " + regNo + " already exists", HttpStatus.CONFLICT);
        }

        String category = (String) payload.getOrDefault("category", "Economy");
        Vehicle vehicle = instantiateByCategory(category);
        applyPayloadToVehicle(vehicle, payload, imageFile);
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        Vehicle saved = vehicleRepository.save(vehicle);

        // Create default GPSDevice for the vehicle
        GPSDevice gps = new GPSDevice(saved.getVehicleId(), 31.5204, 74.3587, 0.0);
        gpsDeviceRepository.save(gps);

        return saved;
    }

    public Vehicle updateVehicle(Long id, Map<String, Object> payload, MultipartFile imageFile) {
        Vehicle existing = getVehicleById(id);
        applyPayloadToVehicle(existing, payload, imageFile);
        if (payload.get("status") != null) {
            existing.setStatus(VehicleStatus.valueOf(payload.get("status").toString()));
        }
        return vehicleRepository.save(existing);
    }

    public Vehicle transferBranch(Long vehicleId, Long targetBranchId) {
        Vehicle vehicle = getVehicleById(vehicleId);
        branchRepository.findById(targetBranchId)
                .orElseThrow(() -> new BusinessRuleException("Target branch not found", HttpStatus.NOT_FOUND));
        vehicle.setBranchId(targetBranchId);
        return vehicleRepository.save(vehicle);
    }

    public Vehicle deactivateVehicle(Long vehicleId) {
        Vehicle vehicle = getVehicleById(vehicleId);
        vehicle.setStatus(VehicleStatus.DEACTIVATED);
        return vehicleRepository.save(vehicle);
    }

    public List<GPSDevice> getAllGpsDevices() {
        return gpsDeviceRepository.findAll();
    }

    public GPSDevice updateGpsLocation(Long vehicleId, double lat, double lng, double speedKmH) {
        GPSDevice gps = gpsDeviceRepository.findByVehicleId(vehicleId)
                .orElse(new GPSDevice(vehicleId, lat, lng, speedKmH));
        gps.setLastLatitude(lat);
        gps.setLastLongitude(lng);
        gps.setSpeedKmH(speedKmH);
        gps.setLastUpdated(LocalDateTime.now());
        return gpsDeviceRepository.save(gps);
    }

    private Vehicle instantiateByCategory(String category) {
        return switch (category.toUpperCase()) {
            case "ECONOMY" -> new Economy();
            case "SEDAN" -> new Sedan();
            case "SUV" -> new SUV();
            case "LUXURYCAR", "LUXURY" -> new LuxuryCar();
            case "VAN" -> new Van();
            default -> throw new BusinessRuleException("Unknown vehicle category: " + category);
        };
    }

    private void applyPayloadToVehicle(Vehicle v, Map<String, Object> payload, MultipartFile imageFile) {
        if (payload.get("registrationNo") != null) v.setRegistrationNo(payload.get("registrationNo").toString().trim());
        if (payload.get("make") != null) v.setMake(payload.get("make").toString());
        if (payload.get("model") != null) v.setModel(payload.get("model").toString());
        if (payload.get("year") != null) v.setYear(Integer.parseInt(payload.get("year").toString()));
        if (payload.get("seats") != null) v.setSeats(Integer.parseInt(payload.get("seats").toString()));
        if (payload.get("fuelType") != null) v.setFuelType(payload.get("fuelType").toString());
        if (payload.get("transmission") != null) {
            v.setTransmission(TransmissionType.valueOf(payload.get("transmission").toString().toUpperCase()));
        }
        if (payload.get("mileage") != null) v.setMileage(Double.parseDouble(payload.get("mileage").toString()));
        if (payload.get("ratePerDay") != null) v.setRatePerDay(Double.parseDouble(payload.get("ratePerDay").toString()));
        if (payload.get("branchId") != null) v.setBranchId(Long.valueOf(payload.get("branchId").toString()));

        if (imageFile != null && !imageFile.isEmpty()) {
            v.setImageUrl(fileStorageService.storeFile(imageFile, "vehicles"));
        } else if (payload.get("imageUrl") != null && !payload.get("imageUrl").toString().isBlank()) {
            v.setImageUrl(payload.get("imageUrl").toString());
        }
    }
}
