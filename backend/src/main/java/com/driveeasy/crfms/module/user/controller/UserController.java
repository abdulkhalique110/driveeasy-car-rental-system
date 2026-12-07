package com.driveeasy.crfms.module.user.controller;

import com.driveeasy.crfms.module.user.contract.ICustomerVerification;
import com.driveeasy.crfms.module.user.model.Customer;
import com.driveeasy.crfms.module.user.model.Driver;
import com.driveeasy.crfms.module.user.model.User;
import com.driveeasy.crfms.module.user.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final ICustomerVerification verificationService;
    private final UserService userService;

    public UserController(ICustomerVerification verificationService, UserService userService) {
        this.verificationService = verificationService;
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET_MANAGER', 'BRANCH_STAFF')")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createUser(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(userService.createStaffOrAdminUser(payload));
    }

    @GetMapping("/customers")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(verificationService.getAllCustomers());
    }

    @GetMapping("/customers/pending")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<List<Customer>> getPendingVerifications() {
        return ResponseEntity.ok(verificationService.getPendingVerifications());
    }

    @PostMapping("/customers/{id}/approve")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<Customer> approveCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(verificationService.approveCustomer(id));
    }

    @PostMapping("/customers/{id}/reject")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<Customer> rejectCustomer(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(verificationService.rejectCustomer(id, body.get("reason")));
    }

    @PostMapping("/customers/{id}/blacklist")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<Customer> blacklistCustomer(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean blacklisted = Boolean.parseBoolean(String.valueOf(body.getOrDefault("blacklisted", true)));
        String reason = (String) body.get("reason");
        return ResponseEntity.ok(verificationService.setBlacklistStatus(id, blacklisted, reason));
    }

    @PostMapping("/customers/documents")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Customer> uploadDocuments(
            Authentication auth,
            @RequestParam(required = false) String cnic,
            @RequestParam(required = false) String licenseNo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate licenseExpiry,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) MultipartFile cnicFront,
            @RequestParam(required = false) MultipartFile cnicBack,
            @RequestParam(required = false) MultipartFile licenseImage,
            @RequestParam(required = false) String cnicFrontPreset,
            @RequestParam(required = false) String cnicBackPreset,
            @RequestParam(required = false) String licensePreset
    ) {
        User current = userService.getByUsername(auth.getName());
        return ResponseEntity.ok(userService.updateCustomerDocuments(
                current.getUserId(), cnic, licenseNo, licenseExpiry, dateOfBirth, address,
                cnicFront, cnicBack, licenseImage, cnicFrontPreset, cnicBackPreset, licensePreset
        ));
    }

    @GetMapping("/drivers")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN', 'BRANCH_STAFF')")
    public ResponseEntity<List<Driver>> getAllDrivers(@RequestParam(required = false) Boolean availableOnly) {
        if (Boolean.TRUE.equals(availableOnly)) {
            return ResponseEntity.ok(userService.getAvailableDrivers());
        }
        return ResponseEntity.ok(userService.getAllDrivers());
    }
}
