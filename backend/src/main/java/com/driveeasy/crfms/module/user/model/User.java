package com.driveeasy.crfms.module.user.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long userId;

    @Column(unique = true, nullable = false)
    protected String username;

    @JsonIgnore
    @Column(nullable = false)
    protected String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    protected Role role;

    protected String phone;
    protected String email;

    public User() {}

    public User(String username, String passwordHash, Role role, String phone, String email) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.phone = phone;
        this.email = email;
    }

    public boolean login(String rawUsername) {
        return this.username != null && this.username.equals(rawUsername);
    }

    public void logout() {
        // Stateless JWT logout hook
    }

    public void resetPassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
