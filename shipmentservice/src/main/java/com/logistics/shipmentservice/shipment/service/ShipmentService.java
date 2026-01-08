package com.logistics.shipmentservice.shipment.service;

import com.logistics.shipmentservice.auth.entity.User;
import com.logistics.shipmentservice.shipment.entity.DriverProfile;
import com.logistics.shipmentservice.shipment.entity.Shipment;
import com.logistics.shipmentservice.shipment.entity.ShipmentStatus;
import com.logistics.shipmentservice.shipment.repository.ShipmentRepository;
import org.hibernate.ResourceClosedException;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.sql.Driver;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {
    private final ShipmentRepository shipmentRepository;
    private final DriverService driverService;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);


    @Autowired
    public ShipmentService(ShipmentRepository shipmentRepository,DriverService driverService){
        this.shipmentRepository=shipmentRepository;
        this.driverService=driverService;
    }
    private User userReference(UUID userId) {
        User user = new User();
        user.setId(userId);   // ONLY ID, NO DB CALL
        return user;
    }
    public Shipment createShipment(UUID userId,
                                   double pickupLat,
                                   double pickupLng,
                                   double dropLat,
                                   double dropLng,
                                   Double weight,
                                   Double volume,
                                   String description,
                                   LocalDateTime biddingEndTime){
        if(userId==null){
            throw new IllegalArgumentException("Shipment cannot be null");
        }
        Point pickup=geometryFactory.createPoint(new Coordinate(pickupLng,pickupLat));
        Point drop=geometryFactory.createPoint(new Coordinate(dropLng,dropLat));

        Shipment shipment = new Shipment();
        shipment.setId(UUID.randomUUID());
        shipment.setUser(userReference(userId));
        shipment.setPickupLocation(pickup);
        shipment.setDropLocation(drop);
        shipment.setWeight(weight);
        shipment.setVolume(volume);
        shipment.setDescription(description);
        shipment.setStatus(ShipmentStatus.OPEN);
        shipment.setBiddingEndTime(biddingEndTime);


        return shipmentRepository.save(shipment);
    }
    public Shipment getShipmentById(UUID shipmentId){
        Shipment shipment =shipmentRepository.findById(shipmentId);
        if(shipment==null){
            throw new ResourceClosedException("Shipment not found for id:"+shipmentId);
        }
        return shipment;
    }
    public List<Shipment> getShipmentsByUser(UUID userId){
        return shipmentRepository.findShipmentsByUser(userId);
    }
    public Shipment getActiveShipmentForDriver(UUID driverId){
        return shipmentRepository.findActiveShipmentForDriver(driverId);
    }
    public List<Shipment> findNearbyShipment(double driverLat,double driverLng,double radius){
        return shipmentRepository.findNearByShipment(driverLat,driverLng,radius);
    }
    public void assignDriverToShipment(UUID shipmentId,UUID driverId){
        Shipment shipment =getShipmentById(shipmentId);
        if(shipment.getStatus()!=ShipmentStatus.OPEN){
            throw new IllegalStateException("Shipment is not open for assignemnt");
        }
        if(!driverService.isDriverAvailable(driverId)){
            throw new IllegalStateException("Driver is not available for assignment");
        }
        shipmentRepository.assignDriverToShipment(driverId,shipmentId);
        driverService.markDriverUnavailable(driverId);
    }
    public void markShipmentAsDelivered(UUID shipmentId){
        Shipment shipment =getShipmentById(shipmentId);
        if(shipment.getStatus()!=ShipmentStatus.ASSIGNED){
            throw new IllegalStateException("Shipment is not currently assigned");
        }
        shipmentRepository.markAsDelivered(shipmentId);
        DriverProfile driver=shipment.getAssignedDriver();

        if(driver!=null){
            UUID driverId=driver.getDriverId();
            driverService.markDriverAvailable(driverId);
        }
    }
    public List<Shipment> getShipmentsByStatus(ShipmentStatus status) {
        return shipmentRepository.findByStatus(status);
    }
}
