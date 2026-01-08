package com.logistics.shipmentservice.shipment.repository;

import com.logistics.shipmentservice.shipment.entity.Shipment;
import com.logistics.shipmentservice.shipment.entity.ShipmentStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@Transactional
public class ShipmentRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public Shipment save(Shipment shipment){
        entityManager.persist(shipment);
        return shipment;
    }
    public Shipment findById(UUID shipmentId){
        return entityManager.find(Shipment.class,shipmentId);
    }
    public List<Shipment> findNearByShipment(double driverLat,double driverLong,double radius){
        String sql= """
                Select * 
                from shipments s
                WHERE s.status='OPEN'
                AND s.bidding_end_time>NOW()
                AND ST_DWITHIN(s.pickup_location,ST_SetSRID(ST_MakePoint(:lng,:lat),4326)::geography,
                :radius
                )
                ORDER BY s.bidding_end_time ASC
                """;
        return entityManager.createNativeQuery(sql,Shipment.class)
                .setParameter("lat",driverLat)
                .setParameter("lng",driverLong)
                .setParameter("radius",radius)
                .getResultList();
    }
    public void assignDriverToShipment(UUID driver_id,UUID shipment_id){
        String sql= """
                UPDATE shipments
                SET assigned_driver_id=:driver_id,
                status='ASSIGNED'
                updated_at=NOW()
                WHERE id=:shipment_id
                """;
        entityManager.createNativeQuery(sql,Shipment.class)
                .setParameter("driver_id",driver_id)
                .setParameter("shipment_id",shipment_id).executeUpdate();
    }
    public void markAsDelivered(UUID shipmentId) {

        String sql = """
            UPDATE shipments
            SET status = 'DELIVERED',
                updated_at = NOW()
            WHERE id = :shipmentId
        """;

        entityManager
                .createNativeQuery(sql)
                .setParameter("shipmentId", shipmentId)
                .executeUpdate();
    }
    public List<Shipment> findShipmentsByUser(UUID userId) {

        String sql = """
            SELECT *
            FROM shipments
            WHERE user_id = :userId
            ORDER BY created_at DESC
        """;

        return entityManager
                .createNativeQuery(sql, Shipment.class)
                .setParameter("userId", userId)
                .getResultList();
    }
    public Shipment findActiveShipmentForDriver(UUID driverId) {

        String sql = """
            SELECT *
            FROM shipments
            WHERE assigned_driver_id = :driverId
              AND status IN ('ASSIGNED')
            LIMIT 1
        """;

        List<Shipment> result = entityManager
                .createNativeQuery(sql, Shipment.class)
                .setParameter("driverId", driverId)
                .getResultList();

        return result.isEmpty() ? null : result.get(0);
    }
    public List<Shipment> findByStatus(ShipmentStatus status) {
        String sql = "SELECT s FROM Shipment s WHERE s.status = :status ORDER BY s.createdAt DESC";
        TypedQuery<Shipment> query = entityManager.createQuery(sql, Shipment.class);
        query.setParameter("status", status);
        return query.getResultList();
    }

}
