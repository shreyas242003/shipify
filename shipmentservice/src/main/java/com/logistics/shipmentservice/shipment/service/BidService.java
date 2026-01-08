package com.logistics.shipmentservice.shipment.service;

import com.logistics.shipmentservice.shipment.entity.Shipment;
import com.logistics.shipmentservice.shipment.entity.ShipmentStatus;
import com.logistics.shipmentservice.shipment.repository.BidRepository;
import com.logistics.shipmentservice.shipment.repository.ShipmentRepository;
import org.hibernate.ResourceClosedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final ShipmentRepository shipmentRepository;

    @Autowired
    public BidService(BidRepository bidRepository, ShipmentRepository shipmentRepository) {
        this.bidRepository = bidRepository;
        this.shipmentRepository = shipmentRepository;
    }


    public void placeBid(UUID shipmentId, UUID driverId, Double bidAmount) {
        if (bidAmount == null || bidAmount <= 0) {
            throw new IllegalArgumentException("Bid amount must be positive");
        }


        Shipment shipment = shipmentRepository.findById(shipmentId);
        if (shipment == null) {
            throw new ResourceClosedException("Shipment not found for id: " + shipmentId);
        }


        if (shipment.getStatus() != com.logistics.shipmentservice.shipment.entity.ShipmentStatus.OPEN) {
            throw new IllegalStateException("Cannot place bid. Shipment is not OPEN");
        }


        if (bidRepository.hasDriverBidOnShipment(shipmentId, driverId)) {
            throw new IllegalStateException("Driver has already placed a bid on this shipment");
        }


        bidRepository.placeBid(shipmentId, driverId, bidAmount);
    }


    public List<Object[]> getBidsForShipment(UUID shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId);
        if (shipment == null) {
            throw new ResourceClosedException("Shipment not found for id: " + shipmentId);
        }

        return bidRepository.findBidsForShipment(shipmentId);
    }


    public Object[] getLowestBid(UUID shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId);
        if (shipment == null) {
            throw new ResourceClosedException("Shipment not found for id: " + shipmentId);
        }

        Object[] lowestBid = bidRepository.findLowestBidForShipment(shipmentId);
        if (lowestBid == null) {
            throw new IllegalStateException("No bids found for this shipment");
        }

        return lowestBid;
    }


    public int countBids(UUID shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId);
        if (shipment == null) {
            throw new ResourceClosedException("Shipment not found for id: " + shipmentId);
        }

        return bidRepository.countBidsForShipment(shipmentId);
    }


    public void deleteBids(UUID shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId);
        if (shipment == null) {
            throw new ResourceClosedException("Shipment not found for id: " + shipmentId);
        }

        bidRepository.deleteBidsForShipment(shipmentId);
    }
}
