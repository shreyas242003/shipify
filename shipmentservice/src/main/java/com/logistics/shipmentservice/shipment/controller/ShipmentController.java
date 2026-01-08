package com.logistics.shipmentservice.shipment.controller;

import com.logistics.shipmentservice.shipment.entity.Shipment;
import com.logistics.shipmentservice.shipment.entity.ShipmentStatus;
import com.logistics.shipmentservice.shipment.service.ShipmentService;
import org.geolatte.geom.V;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipments")

public class ShipmentController {
    private final ShipmentService shipmentService;
    public ShipmentController(ShipmentService shipmentService){
        this.shipmentService=shipmentService;
    }
    @PostMapping
    public ResponseEntity<Shipment> createShipment(
            @RequestParam UUID userId,
            @RequestParam double pickupLat,
            @RequestParam double pickupLng,
            @RequestParam double dropLat,
            @RequestParam double dropLng,
            @RequestParam Double weight,
            @RequestParam Double volume,
            @RequestParam(required = false) String description,
            @RequestParam LocalDateTime biddingEndTime
    ) {

        Shipment shipment = shipmentService.createShipment(
                userId,
               pickupLat,
                pickupLng,
                dropLat,
                dropLng,
                weight,
                volume,
                description,
                biddingEndTime
        );
        return new ResponseEntity<>(shipment, HttpStatus.CREATED);
    }
    @GetMapping("/{shipmentId}")
    public ResponseEntity<Shipment>getShipment(@PathVariable UUID shipmentId){
        Shipment shipment =shipmentService.getShipmentById(shipmentId);
        return ResponseEntity.ok(shipment);
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Shipment>> getShipmentsByUser(@PathVariable UUID userId){
        List<Shipment> shipments=shipmentService.getShipmentsByUser(userId);
        return ResponseEntity.ok(shipments);
    }
    @PostMapping("/{shipmentId}/assign-driver")
    public ResponseEntity<Void> assignDriver(
            @PathVariable UUID shipmentId,
            @PathVariable UUID driverId
    ){
        shipmentService.assignDriverToShipment(shipmentId,driverId);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/status/{status}")
    public ResponseEntity<List<Shipment>> getStatus(@PathVariable ShipmentStatus status){
        List<Shipment> shipments=shipmentService.getShipmentsByStatus(status);
        return ResponseEntity.ok(shipments);
    }

}
