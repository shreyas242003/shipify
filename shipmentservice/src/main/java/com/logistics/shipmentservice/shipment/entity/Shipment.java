package com.logistics.shipmentservice.shipment.entity;

import jakarta.persistence.*;
import com.logistics.shipmentservice.auth.entity.User;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;

import java.util.UUID;

@Entity
    @Table(name = "shipments")
    public class Shipment {

        @Id
        @GeneratedValue
        private UUID id;

        // user who created shipment
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "user_id", nullable = false)
        private User user;

        // pickup location (PostGIS)
        @Column(name = "pickup_location", columnDefinition = "geography(Point,4326)", nullable = false)
        private Point pickupLocation;

        // drop location (PostGIS)
        @Column(name = "drop_location", columnDefinition = "geography(Point,4326)", nullable = false)
        private Point dropLocation;

        @Column(nullable = false)
        private Double weight;

        @Column(nullable = false)
        private Double volume;

        private String description;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private ShipmentStatus status;

        @Column(name = "bidding_end_time", nullable = false)
        private LocalDateTime biddingEndTime;

        // driver who won the bid (nullable until assigned)
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "assigned_driver_id")
        private DriverProfile assignedDriver;

        @Column(name = "created_at", updatable = false)
        private LocalDateTime createdAt;

        @Column(name = "updated_at")
        private LocalDateTime updatedAt;

        @PrePersist
        protected void onCreate() {
            createdAt = LocalDateTime.now();
            updatedAt = LocalDateTime.now();
            status = ShipmentStatus.OPEN;
        }

        @PreUpdate
        protected void onUpdate() {
            updatedAt = LocalDateTime.now();
        }

        // getters and setters (no Lombok)

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }

        public Point getPickupLocation() {
            return pickupLocation;
        }

        public void setPickupLocation(Point pickupLocation) {
            this.pickupLocation = pickupLocation;
        }

        public Point getDropLocation() {
            return dropLocation;
        }

        public void setDropLocation(Point dropLocation) {
            this.dropLocation = dropLocation;
        }

        public Double getWeight() {
            return weight;
        }

        public void setWeight(Double weight) {
            this.weight = weight;
        }

        public Double getVolume() {
            return volume;
        }

        public void setVolume(Double volume) {
            this.volume = volume;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public ShipmentStatus getStatus() {
            return status;
        }

        public void setStatus(ShipmentStatus status) {
            this.status = status;
        }

        public LocalDateTime getBiddingEndTime() {
            return biddingEndTime;
        }

        public void setBiddingEndTime(LocalDateTime biddingEndTime) {
            this.biddingEndTime = biddingEndTime;
        }

        public DriverProfile getAssignedDriver() {
            return assignedDriver;
        }

        public void setAssignedDriver(DriverProfile assignedDriver) {
            this.assignedDriver = assignedDriver;
        }
    }


