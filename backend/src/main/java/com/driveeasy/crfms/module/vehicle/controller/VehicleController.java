package com.driveeasy.crfms.module.vehicle.controller;

import com.driveeasy.crfms.module.vehicle.model.GPSDevice;
import com.driveeasy.crfms.module.vehicle.model.TransmissionType;
import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.driveeasy.crfms.module.vehicle.service.VehicleSearchService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleSearchService vehicleSearchService;

    public VehicleController(VehicleSearchService vehicleSearchService) {
        this.vehicleSearchService = vehicleSearchService;
    }

    @GetMapping
    public ResponseEntity<List<Vehicle>> getAllVehicles() {
        return ResponseEntity.ok(vehicleSearchService.getAllVehicles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehicle> getVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleSearchService.getVehicleById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Vehicle>> searchVehicles(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) TransmissionType transmission
    ) {
        return ResponseEntity.ok(vehicleSearchService.searchAvailableVehicles(
                city, branchId, pickupDate, returnDate, category, maxPrice, transmission
        ));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<Vehicle> createVehicle(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(vehicleSearchService.createVehicle(payload, null));
    }

    @PostMapping(value = "/with-image", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<Vehicle> createVehicleWithImage(
            @RequestParam Map<String, Object> payload,
            @RequestParam(required = false) MultipartFile image
    ) {
        return ResponseEntity.ok(vehicleSearchService.createVehicle(payload, image));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<Vehicle> updateVehicle(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(vehicleSearchService.updateVehicle(id, payload, null));
    }

    @PostMapping("/{id}/transfer")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<Vehicle> transferVehicle(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(vehicleSearchService.transferBranch(id, body.get("branchId")));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<Vehicle> deactivateVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleSearchService.deactivateVehicle(id));
    }

    @GetMapping("/gps")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN', 'BRANCH_STAFF')")
    public ResponseEntity<List<GPSDevice>> getAllGps() {
        return ResponseEntity.ok(vehicleSearchService.getAllGpsDevices());
    }

    @PostMapping("/{id}/gps")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN', 'DRIVER')")
    public ResponseEntity<GPSDevice> updateGps(@PathVariable Long id, @RequestBody Map<String, Double> body) {
        return ResponseEntity.ok(vehicleSearchService.updateGpsLocation(
                id,
                body.getOrDefault("latitude", 31.5204),
                body.getOrDefault("longitude", 74.3587),
                body.getOrDefault("speedKmH", 0.0)
        ));
    }
}
