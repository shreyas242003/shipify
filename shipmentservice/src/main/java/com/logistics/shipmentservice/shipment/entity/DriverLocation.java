package com.logistics.shipmentservice.shipment.entity;

import com.logistics.shipmentservice.auth.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_location")
public class DriverLocation {

    /* ------------------------------------
       Shared Primary Key with users table
       ------------------------------------ */
    @Id
    @Column(name = "driver_id", nullable = false)
    private UUID driverId;

    /* ------------------------------------
       Maps driver_id → users.id
       ------------------------------------ */
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "driver_id")
    private User driver;

    /* ------------------------------------
       PostGIS location (longitude, latitude)
       ------------------------------------ */
    @Column(
            name = "location",
            columnDefinition = "GEOGRAPHY(Point, 4326)"
    )
    private Object location;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    /* ------------------------------------
       Lifecycle
       ------------------------------------ */
    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }

    /* ------------------------------------
       Getters & Setters
       ------------------------------------ */
    public UUID getDriverId() {
        return driverId;
    }

    public User getDriver() {
        return driver;
    }

    public Object getLocation() {
        return location;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setDriver(User driver) {
        this.driver = driver;
    }

    public void setLocation(Object location) {
        this.location = location;
    }
}
