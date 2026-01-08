package com.logistics.shipmentservice.shipment.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.UUID;
@Repository
@Transactional
public class DriverProfileRepository {
    @PersistenceContext
    private EntityManager entityManager;
    public void createDriverProfile(
            UUID driverId,
            String vehicleType,
            String vehicleNumber,
            Double capacityKg
    ) {

        String sql = """
            INSERT INTO driver_profile (
                driver_id,
                vehicle_type,
                vehicle_number,
                capacity_kg,
                is_available,
                created_at,
                updated_at
            )
            VALUES (
                :driverId,
                :vehicleType,
                :vehicleNumber,
                :capacityKg,
                true,
                NOW(),
                NOW()
            )
        """;

        entityManager
                .createNativeQuery(sql)
                .setParameter("driverId", driverId)
                .setParameter("vehicleType", vehicleType)
                .setParameter("vehicleNumber", vehicleNumber)
                .setParameter("capacityKg", capacityKg)
                .executeUpdate();
    }
    public boolean isDriverAvailable(UUID driverId) {

        String sql = """
            SELECT is_available
            FROM driver_profile
            WHERE driver_id = :driverId
        """;

        Object result = entityManager
                .createNativeQuery(sql)
                .setParameter("driverId", driverId)
                .getSingleResult();

        return Boolean.TRUE.equals(result);
    }
    public void markDriverUnavailable(UUID driverId) {

        String sql = """
            UPDATE driver_profile
            SET is_available = false,
                updated_at = NOW()
            WHERE driver_id = :driverId
        """;

        entityManager
                .createNativeQuery(sql)
                .setParameter("driverId", driverId)
                .executeUpdate();
    }
    public void markDriverAvailable(UUID driverId) {

        String sql = """
            UPDATE driver_profile
            SET is_available = true,
                updated_at = NOW()
            WHERE driver_id = :driverId
        """;

        entityManager
                .createNativeQuery(sql)
                .setParameter("driverId", driverId)
                .executeUpdate();
    }
    public Object[] getDriverProfile(UUID driverId) {

        String sql = """
            SELECT
                vehicle_type,
                vehicle_number,
                capacity_kg,
                is_available
            FROM driver_profile
            WHERE driver_id = :driverId
        """;

        return (Object[]) entityManager
                .createNativeQuery(sql)
                .setParameter("driverId", driverId)
                .getSingleResult();
    }
}
