package com.logistics.shipmentservice.shipment.service;

import com.logistics.shipmentservice.shipment.repository.DriverLocationRepository;
import com.logistics.shipmentservice.shipment.repository.DriverProfileRepository;
import org.hibernate.ResourceClosedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.stereotype.Service;


import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class DriverService {
    private final DriverProfileRepository driverProfileRepository;
    private final DriverLocationRepository driverLocationRepository;
    @Autowired
    public DriverService(DriverProfileRepository driverProfileRepository,DriverLocationRepository driverLocationRepository){
        this.driverProfileRepository=driverProfileRepository;
        this.driverLocationRepository=driverLocationRepository;
    }
    public void createDriverProfile(UUID driverId, String vehicleType, String vehicleNumber, Double capacityKg){
        if(driverId==null || vehicleType==null || capacityKg==null){
            throw new IllegalArgumentException("All parameters are required for creation driver profile");
        }
        Object[] existingProfile =driverProfileRepository.getDriverProfile(driverId);
    if(existingProfile!=null){
        throw new IllegalStateException("Driver Profile already exist for id:"+ driverId);
   }
        driverProfileRepository.createDriverProfile(driverId,vehicleType,vehicleNumber,capacityKg);
    }
    public Object[] getDriverProfile(UUID driverId){
        Object[] profile =driverProfileRepository.getDriverProfile(driverId);
        if(profile==null){
            throw new ResourceClosedException( "Driver profile not found for id:"+ driverId);
        }
        return profile;
    }
    public void updateDriverProfile(UUID driverId,String vehicleType,String vehicleNumber,Double capacityKg){
        Object[] profile=getDriverProfile(driverId);
        if(profile==null){
            throw new ResourceClosedException("Driver profile not found ");
        }
        driverProfileRepository.createDriverProfile(driverId,vehicleType,vehicleNumber,capacityKg);
    }
    public boolean isDriverAvailable(UUID driverId){
        return driverProfileRepository.isDriverAvailable(driverId);

    }
    public void markDriverUnavailable(UUID driverId){
        if(!driverProfileRepository.isDriverAvailable(driverId)){
            return;
        }
        driverProfileRepository.markDriverUnavailable(driverId);
    }
    public void markDriverAvailable(UUID driverId){
        if(driverProfileRepository.isDriverAvailable(driverId)){
            return;
        }
        driverProfileRepository.markDriverAvailable(driverId);
    }
    public void updateDriverLocation(UUID driverId,double lat,double lng){
        if(lat< -90|| lat>90||lng< -180|| lng>180){
            throw new IllegalArgumentException("Invalid latitude or longitude");
        }
        if(!isDriverAvailable(driverId)){
            throw new IllegalStateException("Cannot update location.Driver is unavailable");
        }
        driverLocationRepository.upsertDriverLocation(driverId,lat,lng);
    }
    public Point getDriverLocation(UUID driverId){
        Point location= driverLocationRepository.findDriverLocation(driverId);
        if(location==null){
            throw new ResourceClosedException("Driver location not found for id:"+ driverId);
        }
        return location;
    }
    public List<Object[]> findNearbyDrivers(double pickupLat, double pickupLng, double radius){
        List<Object[]>drivers=driverLocationRepository.findNearByDrivers(pickupLat,pickupLng,radius);
        drivers.removeIf(driver->{
            UUID driverId=(UUID) driver[0];
            return !isDriverAvailable(driverId);
        });
        return drivers;
    }
    public void driverGoOffline(UUID driverId){
        markDriverUnavailable(driverId);
        driverLocationRepository.deleteDriverLocation(driverId);
    }
    public void driverGoOnline(UUID driverId, double lat, double lng) {
        Object[] profile = driverProfileRepository.getDriverProfile(driverId);
        if (profile == null) {
            throw new ResourceClosedException("Driver profile not found. Cannot go online.");
        }

        markDriverAvailable(driverId);
        updateDriverLocation(driverId, lat, lng);
    }
}
