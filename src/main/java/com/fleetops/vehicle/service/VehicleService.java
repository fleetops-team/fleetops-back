package com.fleetops.vehicle.service;

import com.fleetops.common.exception.DuplicateResourceException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.vehicle.dto.CreateVehicleRequest;
import com.fleetops.vehicle.dto.UpdateVehicleRequest;
import com.fleetops.vehicle.dto.VehicleResponse;
import com.fleetops.vehicle.entity.Vehicle;
import com.fleetops.vehicle.entity.VehicleStatus;
import com.fleetops.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<VehicleResponse> findAll() {
        return vehicleRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VehicleResponse> findAvailable() {
        return vehicleRepository.findByStatusAndActiveTrue(VehicleStatus.AVAILABLE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public VehicleResponse findById(Long id) {
        return toResponse(getActiveVehicle(id));
    }

    public VehicleResponse create(CreateVehicleRequest request) {
        if (vehicleRepository.existsByRegistrationNumber(request.registrationNumber())) {
            throw new DuplicateResourceException(
                    "Vehicle with registration number " + request.registrationNumber() + " already exists"
            );
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setRegistrationNumber(request.registrationNumber());
        vehicle.setModel(request.model());
        vehicle.setCapacityKg(request.capacityKg());
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicle.setActive(true);

        return toResponse(vehicleRepository.save(vehicle));
    }

    public VehicleResponse update(Long id, UpdateVehicleRequest request) {
        Vehicle vehicle = getActiveVehicle(id);

        if (vehicleRepository.existsByRegistrationNumberAndIdNot(request.registrationNumber(), id)) {
            throw new DuplicateResourceException(
                    "Vehicle with registration number " + request.registrationNumber() + " already exists"
            );
        }

        vehicle.setRegistrationNumber(request.registrationNumber());
        vehicle.setModel(request.model());
        vehicle.setCapacityKg(request.capacityKg());
        vehicle.setStatus(request.status());

        return toResponse(vehicleRepository.save(vehicle));
    }

    public VehicleResponse updateStatus(Long id, VehicleStatus status) {
        Vehicle vehicle = getActiveVehicle(id);
        vehicle.setStatus(status);

        return toResponse(vehicleRepository.save(vehicle));
    }

    public void deleteById(Long id) {
        Vehicle vehicle = getActiveVehicle(id);
        vehicle.setActive(false);

        vehicleRepository.save(vehicle);
    }

    private Vehicle getActiveVehicle(Long id) {
        return vehicleRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle with id " + id + " not found"
                ));
    }

    private VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getRegistrationNumber(),
                vehicle.getModel(),
                vehicle.getCapacityKg(),
                vehicle.getStatus()
        );
    }
}