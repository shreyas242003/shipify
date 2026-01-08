package com.logistics.shipmentservice.shipment.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@Transactional
public class BidRepository {

    @PersistenceContext
    private EntityManager entityManager;



    public void placeBid(UUID shipmentId, UUID driverId, Double bidAmount) {
//Even though the shipment_id and driver_id are the Objects of the Shipment and driver entity
//but still while inserting it will insert it due to the parameter
        String sql = """
            INSERT INTO bids (
                shipment_id,
                driver_id,
                bid_amount,
                created_at
            )
            VALUES (
                :shipmentId,
                :driverId,
                :bidAmount,
                NOW()
            )
        """;

        entityManager
                .createNativeQuery(sql)
                .setParameter("shipmentId", shipmentId)
                .setParameter("driverId", driverId)
                .setParameter("bidAmount", bidAmount)
                .executeUpdate();
    }


    public Object[] findLowestBidForShipment(UUID shipmentId) {

        String sql = """
            SELECT driver_id, bid_amount
            FROM bids
            WHERE shipment_id = :shipmentId
            ORDER BY bid_amount ASC, created_at ASC
            LIMIT 1
        """;

        List<Object[]> result = entityManager
                .createNativeQuery(sql)
                .setParameter("shipmentId", shipmentId)
                .getResultList();

        return result.isEmpty() ? null : result.get(0);
    }


    public List<Object[]> findBidsForShipment(UUID shipmentId) {

        String sql = """
            SELECT
                b.driver_id,
                u.name,
                b.bid_amount,v
                b.created_at
            FROM bids b
            JOIN users u ON u.id = b.driver_id
            WHERE b.shipment_id = :shipmentId
            ORDER BY b.bid_amount ASC
        """;

        return entityManager
                .createNativeQuery(sql)
                .setParameter("shipmentId", shipmentId)
                .getResultList();
    }


    public boolean hasDriverBidOnShipment(UUID shipmentId, UUID driverId) {

        String sql = """
            SELECT COUNT(1)
            FROM bids
            WHERE shipment_id = :shipmentId
              AND driver_id = :driverId
        """;

        Number count = (Number) entityManager
                .createNativeQuery(sql)
                .setParameter("shipmentId", shipmentId)
                .setParameter("driverId", driverId)
                .getSingleResult();

        return count.intValue() > 0;
    }


    public int countBidsForShipment(UUID shipmentId) {

        String sql = """
            SELECT COUNT(1)
            FROM bids
            WHERE shipment_id = :shipmentId
        """;

        Number count = (Number) entityManager
                .createNativeQuery(sql)
                .setParameter("shipmentId", shipmentId)
                .getSingleResult();

        return count.intValue();
    }

    public void deleteBidsForShipment(UUID shipmentId) {

        String sql = """
            DELETE FROM bids
            WHERE shipment_id = :shipmentId
        """;

        entityManager
                .createNativeQuery(sql)
                .setParameter("shipmentId", shipmentId)
                .executeUpdate();
    }
}

