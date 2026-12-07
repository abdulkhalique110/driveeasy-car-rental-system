package com.driveeasy.crfms.module.user.service;

import com.driveeasy.crfms.config.FileStorageService;
import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.user.model.*;
import com.driveeasy.crfms.module.user.repository.CustomerRepository;
import com.driveeasy.crfms.module.user.repository.DriverRepository;
import com.driveeasy.crfms.module.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final DriverRepository driverRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    public UserService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            DriverRepository driverRepository,
            PasswordEncoder passwordEncoder,
            FileStorageService fileStorageService
    ) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.driverRepository = driverRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessRuleException("User not found", HttpStatus.NOT_FOUND));
    }

    public User getById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessRuleException("User not found", HttpStatus.NOT_FOUND));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    public List<Driver> getAvailableDrivers() {
        return driverRepository.findByAvailability(DriverAvailability.AVAILABLE);
    }

    public Customer updateCustomerDocuments(
            Long customerId,
            String cnic,
            String licenseNo,
            LocalDate licenseExpiry,
            LocalDate dateOfBirth,
            String address,
            MultipartFile cnicFront,
            MultipartFile cnicBack,
            MultipartFile licenseImage,
            String cnicFrontPreset,
            String cnicBackPreset,
            String licensePreset
    ) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessRuleException("Customer not found", HttpStatus.NOT_FOUND));

        if (cnic != null && !cnic.isBlank()) customer.setCnic(cnic);
        if (licenseNo != null && !licenseNo.isBlank()) customer.setLicenseNo(licenseNo);
        if (licenseExpiry != null) customer.setLicenseExpiry(licenseExpiry);
        if (dateOfBirth != null) customer.setDateOfBirth(dateOfBirth);
        if (address != null && !address.isBlank()) customer.setAddress(address);

        if (cnicFront != null && !cnicFront.isEmpty()) {
            customer.setCnicFrontUrl(fileStorageService.storeFile(cnicFront, "documents"));
        } else if (cnicFrontPreset != null && !cnicFrontPreset.isBlank()) {
            customer.setCnicFrontUrl(cnicFrontPreset);
        }

        if (cnicBack != null && !cnicBack.isEmpty()) {
            customer.setCnicBackUrl(fileStorageService.storeFile(cnicBack, "documents"));
        } else if (cnicBackPreset != null && !cnicBackPreset.isBlank()) {
            customer.setCnicBackUrl(cnicBackPreset);
        }

        if (licenseImage != null && !licenseImage.isEmpty()) {
            customer.setLicenseImageUrl(fileStorageService.storeFile(licenseImage, "documents"));
        } else if (licensePreset != null && !licensePreset.isBlank()) {
            customer.setLicenseImageUrl(licensePreset);
        }

        customer.setVerificationStatus(VerificationStatus.PENDING);
        return customerRepository.save(customer);
    }

    public User createStaffOrAdminUser(Map<String, Object> payload) {
        String username = (String) payload.get("username");
        String password = (String) payload.getOrDefault("password", "Pass@123");
        String roleStr = (String) payload.get("role");
        if (username == null || roleStr == null) {
            throw new BusinessRuleException("Username and role are required");
        }
        if (userRepository.existsByUsername(username)) {
            throw new BusinessRuleException("Username already exists", HttpStatus.CONFLICT);
        }

        Role role = Role.valueOf(roleStr);
        String hash = passwordEncoder.encode(password);
        String fullName = (String) payload.getOrDefault("fullName", username);
        String phone = (String) payload.get("phone");
        String email = (String) payload.get("email");

        switch (role) {
            case BRANCH_STAFF -> {
                BranchStaff staff = new BranchStaff();
                staff.setUsername(username);
                staff.setPasswordHash(hash);
                staff.setFullName(fullName);
                staff.setPhone(phone);
                staff.setEmail(email);
                staff.setEmployeeCode((String) payload.getOrDefault("employeeCode", "EMP-" + System.currentTimeMillis() % 1000));
                if (payload.get("branchId") != null) {
                    staff.setBranchId(Long.valueOf(payload.get("branchId").toString()));
                }
                return userRepository.save(staff);
            }
            case DRIVER -> {
                Driver driver = new Driver();
                driver.setUsername(username);
                driver.setPasswordHash(hash);
                driver.setFullName(fullName);
                driver.setPhone(phone);
                driver.setEmail(email);
                driver.setLicenseNo((String) payload.getOrDefault("licenseNo", "LHR-DRV-001"));
                driver.setAvailability(DriverAvailability.AVAILABLE);
                return userRepository.save(driver);
            }
            case FLEET_MANAGER -> {
                FleetManager fm = new FleetManager();
                fm.setUsername(username);
                fm.setPasswordHash(hash);
                fm.setFullName(fullName);
                fm.setPhone(phone);
                fm.setEmail(email);
                fm.setDepartment((String) payload.getOrDefault("department", "Fleet Operations"));
                return userRepository.save(fm);
            }
            case ADMIN -> {
                Admin admin = new Admin();
                admin.setUsername(username);
                admin.setPasswordHash(hash);
                admin.setFullName(fullName);
                admin.setPhone(phone);
                admin.setEmail(email);
                admin.setClearanceLevel((String) payload.getOrDefault("clearanceLevel", "SUPER_ADMIN"));
                return userRepository.save(admin);
            }
            default -> throw new BusinessRuleException("Use /api/auth/register for Customer accounts");
        }
    }
}
