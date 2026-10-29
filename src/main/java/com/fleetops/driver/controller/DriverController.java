package com.fleetops.driver.controller;

import com.fleetops.driver.dto.CreateDriverRequest;
import com.fleetops.driver.dto.DriverResponse;
import com.fleetops.driver.dto.UpdateDriverAvailabilityRequest;
import com.fleetops.driver.dto.UpdateDriverRequest;
import com.fleetops.driver.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping
    public ResponseEntity<List<DriverResponse>> getAllDrivers() {
        return ResponseEntity.ok(driverService.findAll());
    }

    @GetMapping("/available")
    public ResponseEntity<List<DriverResponse>> getAvailableDrivers() {
        return ResponseEntity.ok(driverService.findAvailable());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> getDriverById(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.findById(id));
    }

    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(
            @Valid @RequestBody CreateDriverRequest request
    ) {
        DriverResponse createdDriver = driverService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdDriver);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DriverResponse> updateDriver(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDriverRequest request
    ) {
        return ResponseEntity.ok(driverService.update(id, request));
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<DriverResponse> updateDriverAvailability(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDriverAvailabilityRequest request
    ) {
        return ResponseEntity.ok(
                driverService.updateAvailability(id, request.available())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable Long id) {
        driverService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}