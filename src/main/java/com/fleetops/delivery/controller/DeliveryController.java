package com.fleetops.delivery.controller;

import com.fleetops.delivery.dto.AssignDeliveryRequest;
import com.fleetops.delivery.dto.ChangeDeliveryStatusRequest;
import com.fleetops.delivery.dto.CreateDeliveryRequest;
import com.fleetops.delivery.dto.DeliveryResponse;
import com.fleetops.delivery.dto.UpdateDeliveryRequest;
import com.fleetops.delivery.entity.DeliveryStatus;
import com.fleetops.delivery.service.DeliveryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping
    public ResponseEntity<List<DeliveryResponse>> getAllDeliveries(
            @RequestParam(required = false) Long driverId,
            @RequestParam(required = false) DeliveryStatus status
    ) {
        return ResponseEntity.ok(deliveryService.findAll(driverId, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeliveryResponse> getDeliveryById(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryService.findById(id));
    }

    @PostMapping
    public ResponseEntity<DeliveryResponse> createDelivery(
            @Valid @RequestBody CreateDeliveryRequest request
    ) {
        DeliveryResponse createdDelivery = deliveryService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdDelivery);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeliveryResponse> updateDeliverySchedule(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeliveryRequest request
    ) {
        return ResponseEntity.ok(deliveryService.updateSchedule(id, request));
    }

    @PutMapping("/{id}/assignment")
    public ResponseEntity<DeliveryResponse> assignDriverAndVehicle(
            @PathVariable Long id,
            @Valid @RequestBody AssignDeliveryRequest request
    ) {
        return ResponseEntity.ok(deliveryService.assign(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<DeliveryResponse> changeDeliveryStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeDeliveryStatusRequest request
    ) {
        return ResponseEntity.ok(deliveryService.changeStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDelivery(@PathVariable Long id) {
        deliveryService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
