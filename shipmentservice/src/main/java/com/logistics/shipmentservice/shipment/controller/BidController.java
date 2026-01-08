package com.logistics.shipmentservice.shipment.controller;

import com.logistics.shipmentservice.exception.ResourceNotFoundException;
import com.logistics.shipmentservice.shipment.service.BidService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bids")

public class BidController {

    private final BidService bidService;
    public BidController(BidService bidService){
        this.bidService=bidService;
    }

    // PLACE A BID

    @PostMapping("/place")
    public ResponseEntity<String> placeBid(
            @RequestParam UUID shipmentId,
            @RequestParam UUID driverId,
            @RequestParam Double bidAmount
    ) {
        try {
            bidService.placeBid(shipmentId, driverId, bidAmount);
            return ResponseEntity.ok("Bid placed successfully");
        } catch (IllegalStateException | IllegalArgumentException | ResourceNotFoundException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }


    // GET ALL BIDS FOR SHIPMENT

    @GetMapping("/shipment/{shipmentId}")
    public ResponseEntity<List<Object[]>> getBidsForShipment(@PathVariable UUID shipmentId) {
        try {
            List<Object[]> bids = bidService.getBidsForShipment(shipmentId);
            return ResponseEntity.ok(bids);
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }


    // GET LOWEST BID (WINNING BID)

    @GetMapping("/shipment/{shipmentId}/lowest")
    public ResponseEntity<Object[]> getLowestBid(@PathVariable UUID shipmentId) {
        try {
            Object[] lowestBid = bidService.getLowestBid(shipmentId);
            return ResponseEntity.ok(lowestBid);
        } catch (ResourceNotFoundException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(new Object[]{ex.getMessage()});
        }
    }


    // COUNT BIDS

    @GetMapping("/shipment/{shipmentId}/count")
    public ResponseEntity<Integer> countBids(@PathVariable UUID shipmentId) {
        try {
            int count = bidService.countBids(shipmentId);
            return ResponseEntity.ok(count);
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }


    // DELETE ALL BIDS FOR SHIPMENT

    @DeleteMapping("/shipment/{shipmentId}")
    public ResponseEntity<String> deleteBids(@PathVariable UUID shipmentId) {
        try {
            bidService.deleteBids(shipmentId);
            return ResponseEntity.ok("All bids deleted for shipment " + shipmentId);
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
