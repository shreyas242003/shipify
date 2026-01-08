package com.logistics.shipmentservice.shipment.repository;

import com.logistics.shipmentservice.shipment.entity.Shipment;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.awt.*;
import java.util.List;
import java.util.UUID;

@Repository
@Transactional
public class DriverLocationRepository {
    @PersistenceContext
    private EntityManager entityManager;
    public void upsertDriverLocation(UUID driverId,double lat,double lng){
        //Excluded represents the row you tried to insert but couldnt because of conflict
        String sql= """
                INSERT INTO driver_location(driver_id,location,last_updated)
                VALUES (:driver_id,ST_SETSRID(ST_MAKEPOINT(:lng,:lat),4326)::geography,
                NOW()
                ON CONFLICT(driver_id)
                DO
                UPDATE SET 
                location=EXCLUDED.location,
                last_updated=NOW()
                
                """;
        entityManager.createNativeQuery(sql, Shipment.class)
                .setParameter("driver_id",driverId)
                .setParameter("lng",lng)
                .setParameter("lat",lat)
                .executeUpdate();
    }
    public Point findDriverLocation(UUID driverId) {

        String sql = """
            SELECT location
            FROM driver_location
            WHERE driver_id = :driverId
        """;

        List<Point> result = entityManager
                .createNativeQuery(sql)
                .setParameter("driverId", driverId)
                .getResultList();

        return result.isEmpty() ? null : result.get(0);
    }
    public List<Object[]>findNearByDrivers(double pickupLat,double pickupLng,double radius){
        String sql= """
                Select
                 u.id,
                 u.name,
                 dp.vehicle_type,
                 dp.capacity_kg,
                 ST_Y(dl.location::geometry) AS lat,
                 ST_X(dl.location::geometry) AS lng
                FROM driver_location dl
                JOIN users u ON u.id=dl.id
                JOIN driver_profile dp ON dp.driver_id=u.id
                WHERE dp.is_available=true
                AND ST_DWITHIN(
                dl.location,
                ST_SetSRID(ST_MAKEPOINT(:lng,:lat),4326)::geography,
                :radius
                )
                """;
        return entityManager.createNativeQuery(sql)
                .setParameter("lat", pickupLat)
                .setParameter("lng", pickupLng)
                .setParameter("radius", radius)
                .getResultList();
    }

    public void deleteDriverLocation(UUID driverId) {

        String sql = """
            DELETE FROM driver_location
            WHERE driver_id = :driverId
        """;

        entityManager
                .createNativeQuery(sql)
                .setParameter("driverId", driverId)
                .executeUpdate();
    }
}

