package com.logistics.shipmentservice.shipment.entity;

import com.logistics.shipmentservice.auth.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_profile")
public class DriverProfile {

    @Id
    @Column(name = "driver_id")
    private UUID driverId;

    /**
     * One-to-One mapping with User
     * driver_id is both PK and FK
     */
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    //Ensures driver_profile.driver_id always matches users.id
    @JoinColumn(name = "driver_id")
    private User user;

    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;

    @Column(name = "vehicle_number", nullable = false, unique = true)
    private String vehicleNumber;

    @Column(name = "capacity_kg", nullable = false)
    private Integer capacityKg;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // -----------------------
    // Lifecycle callbacks
    // -----------------------

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isAvailable = Boolean.TRUE; // default
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // -----------------------
    // Getters and Setters
    // -----------------------

    public UUID getDriverId() {
        return driverId;
    }

    public User getUser() {
        return user;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public Integer getCapacityKg() {
        return capacityKg;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public void setCapacityKg(Integer capacityKg) {
        this.capacityKg = capacityKg;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
}

