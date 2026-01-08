package com.logistics.shipmentservice.shipment.entity;

import com.logistics.shipmentservice.auth.entity.User;
import com.logistics.shipmentservice.auth.service.UserDetailsServiceImpl;
import jakarta.persistence.*;

import java.sql.Driver;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "bids",
        uniqueConstraints = @UniqueConstraint(columnNames = {"shipment_id", "driver_id"})
)
public class Bid {

    @Id
    @GeneratedValue
    private UUID id;

    /* -----------------------------
       Link to Shipment
       ----------------------------- */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    /* -----------------------------
       Link to Driver (User)
       ----------------------------- */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private DriverProfile driver;

    @Column(name = "bid_amount", nullable = false)
    private Double bidAmount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /* -----------------------------
       Lifecycle callback
       ----------------------------- */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /* -----------------------------
       Getters and Setters
       ----------------------------- */
    public UUID getId() {
        return id;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public DriverProfile getDriver() {
        return driver;
    }

    public Double getBidAmount() {
        return bidAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public void setDriver(DriverProfile driver) {
        this.driver = driver;
    }

    public void setBidAmount(Double bidAmount) {
        this.bidAmount = bidAmount;
    }
}