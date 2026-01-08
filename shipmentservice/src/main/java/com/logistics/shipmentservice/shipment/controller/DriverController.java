package com.logistics.shipmentservice.shipment.controller;

import com.logistics.shipmentservice.exception.ResourceNotFoundException;
import com.logistics.shipmentservice.shipment.service.DriverService;
import jakarta.persistence.GeneratedValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.awt.*;
import java.util.*;
import java.util.List;

@RestController
@RequestMapping("/api/driver")
public class DriverController {
    private final DriverService driverService;
    @Autowired
    public DriverController(DriverService driverService){
        this.driverService=driverService;
    }
    @GetMapping("/{driverId}/profile")
    public ResponseEntity<Object[]>getDriverProfile(@PathVariable UUID driverId){
        try{
            Object[] profile = driverService.getDriverProfile(driverId);
            return ResponseEntity.ok(profile);
        }
        catch(ResourceNotFoundException e){
            return ResponseEntity.notFound().build();
        }
    }
    @PostMapping("/{driverId}/profile")
    public ResponseEntity<String>createDriverProfile(@PathVariable UUID driverId,
                                                     @RequestParam String vehicleType,
                                                     @RequestParam String vehicleNumber,
                                                     @RequestParam Double capacityKg){
        driverService.createDriverProfile(driverId,vehicleType,vehicleNumber,capacityKg);
        return ResponseEntity.ok("Driver Profile created Successfully");
    }
    @PostMapping("/{driverId}/online")
    public ResponseEntity<String> goOnline(
            @PathVariable UUID driverId,
            @RequestParam double lat,
            @RequestParam double lng
    ) {
        driverService.driverGoOnline(driverId, lat, lng);
        return ResponseEntity.ok("Driver is now online");
    }

    @PostMapping("/{driverId}/offline")
    public ResponseEntity<String> goOffline(@PathVariable UUID driverId) {
        driverService.driverGoOffline(driverId);
        return ResponseEntity.ok("Driver is now offline");
    }
    @PostMapping("/{driverId}/location")
    public ResponseEntity<String> updateLocation(
            @PathVariable UUID driverId,
            @RequestParam double lat,
            @RequestParam double lng
    ) {
        driverService.updateDriverLocation(driverId, lat, lng);
        return ResponseEntity.ok("Driver location updated");
    }

    @GetMapping("/{driverId}/location")
    public ResponseEntity<Point> getLocation(@PathVariable UUID driverId) {
        Point location = driverService.getDriverLocation(driverId);
        return ResponseEntity.ok(location);
    }
    @GetMapping("/nearby")
    public ResponseEntity<List<Object[]>> findNearbyDrivers(
            @RequestParam double pickupLat,
            @RequestParam double pickupLng,
            @RequestParam double radius
    ) {
        List<Object[]> drivers = driverService.findNearbyDrivers(pickupLat, pickupLng, radius);
        return ResponseEntity.ok(drivers);
    }
    @GetMapping("/{driverId}/available")
    public ResponseEntity<Boolean> isAvailable(@PathVariable UUID driverId) {
        boolean available = driverService.isDriverAvailable(driverId);
        return ResponseEntity.ok(available);
    }
}
