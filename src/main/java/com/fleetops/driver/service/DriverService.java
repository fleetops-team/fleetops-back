package com.fleetops.driver.service;

import com.fleetops.common.exception.DuplicateResourceException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.driver.dto.CreateDriverRequest;
import com.fleetops.driver.dto.DriverResponse;
import com.fleetops.driver.dto.UpdateDriverRequest;
import com.fleetops.driver.entity.Driver;
import com.fleetops.driver.repository.DriverRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverService {

    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<DriverResponse> findAll() {
        return driverRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<DriverResponse> findAvailable() {
        return driverRepository.findByAvailableTrueAndActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DriverResponse findById(Long id) {
        return toResponse(getActiveDriver(id));
    }

    public DriverResponse create(CreateDriverRequest request) {
        if (driverRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new DuplicateResourceException(
                    "Driver with license number " + request.licenseNumber() + " already exists"
            );
        }

        Driver driver = new Driver();
        driver.setFirstName(request.firstName());
        driver.setLastName(request.lastName());
        driver.setPhone(request.phone());
        driver.setLicenseNumber(request.licenseNumber());
        driver.setAvailable(true);
        driver.setActive(true);

        return toResponse(driverRepository.save(driver));
    }

    public DriverResponse update(Long id, UpdateDriverRequest request) {
        Driver driver = getActiveDriver(id);

        if (driverRepository.existsByLicenseNumberAndIdNot(request.licenseNumber(), id)) {
            throw new DuplicateResourceException(
                    "Driver with license number " + request.licenseNumber() + " already exists"
            );
        }

        driver.setFirstName(request.firstName());
        driver.setLastName(request.lastName());
        driver.setPhone(request.phone());
        driver.setLicenseNumber(request.licenseNumber());
        driver.setAvailable(request.available());

        return toResponse(driverRepository.save(driver));
    }

    public DriverResponse updateAvailability(Long id, boolean available) {
        Driver driver = getActiveDriver(id);
        driver.setAvailable(available);

        return toResponse(driverRepository.save(driver));
    }

    public void deleteById(Long id) {
        Driver driver = getActiveDriver(id);
        driver.setActive(false);
        driver.setAvailable(false);

        driverRepository.save(driver);
    }

    private Driver getActiveDriver(Long id) {
        return driverRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Driver with id " + id + " not found"
                ));
    }

    private DriverResponse toResponse(Driver driver) {
        return new DriverResponse(
                driver.getId(),
                driver.getFirstName(),
                driver.getLastName(),
                driver.getPhone(),
                driver.getLicenseNumber(),
                driver.isAvailable()
        );
    }
}