package com.driveeasy.crfms.module.user.service;

import com.driveeasy.crfms.config.JwtService;
import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.user.model.Customer;
import com.driveeasy.crfms.module.user.model.Role;
import com.driveeasy.crfms.module.user.model.User;
import com.driveeasy.crfms.module.user.model.VerificationStatus;
import com.driveeasy.crfms.module.user.repository.CustomerRepository;
import com.driveeasy.crfms.module.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    public AuthService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService
    ) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    public Map<String, Object> registerCustomer(Map<String, Object> payload) {
        String username = (String) payload.get("username");
        String password = (String) payload.get("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessRuleException("Username and password are required");
        }
        if (userRepository.existsByUsername(username.trim())) {
            throw new BusinessRuleException("Username '" + username + "' is already taken", HttpStatus.CONFLICT);
        }

        Customer customer = new Customer();
        customer.setUsername(username.trim());
        customer.setPasswordHash(passwordEncoder.encode(password));
        customer.setRole(Role.CUSTOMER);
        customer.setFullName((String) payload.getOrDefault("fullName", username));
        customer.setEmail((String) payload.get("email"));
        customer.setPhone((String) payload.get("phone"));
        customer.setCnic((String) payload.get("cnic"));
        customer.setLicenseNo((String) payload.get("licenseNo"));
        customer.setAddress((String) payload.get("address"));
        customer.setCnicFrontUrl((String) payload.get("cnicFrontUrl"));
        customer.setCnicBackUrl((String) payload.get("cnicBackUrl"));
        customer.setLicenseImageUrl((String) payload.get("licenseImageUrl"));

        if (payload.get("dateOfBirth") != null && !((String) payload.get("dateOfBirth")).isBlank()) {
            customer.setDateOfBirth(LocalDate.parse((String) payload.get("dateOfBirth")));
        }
        if (payload.get("licenseExpiry") != null && !((String) payload.get("licenseExpiry")).isBlank()) {
            customer.setLicenseExpiry(LocalDate.parse((String) payload.get("licenseExpiry")));
        }

        customer.setVerificationStatus(VerificationStatus.PENDING);
        Customer saved = customerRepository.save(customer);

        return buildAuthResponse(saved);
    }

    public Map<String, Object> login(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessRuleException("User not found", HttpStatus.NOT_FOUND));
        user.login(username);
        return buildAuthResponse(user);
    }

    public void resetPassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessRuleException("User not found", HttpStatus.NOT_FOUND));
        user.resetPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private Map<String, Object> buildAuthResponse(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId());
        claims.put("role", user.getRole().name());
        String token = jwtService.generateToken(userDetails, claims);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);
        return response;
    }
}
