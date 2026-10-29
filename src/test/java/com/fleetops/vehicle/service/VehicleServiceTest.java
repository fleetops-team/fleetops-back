package com.fleetops.vehicle.service;

import com.fleetops.common.exception.DuplicateResourceException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.vehicle.dto.CreateVehicleRequest;
import com.fleetops.vehicle.dto.UpdateVehicleRequest;
import com.fleetops.vehicle.dto.VehicleResponse;
import com.fleetops.vehicle.entity.Vehicle;
import com.fleetops.vehicle.entity.VehicleStatus;
import com.fleetops.vehicle.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleService(vehicleRepository);
    }

    private Vehicle buildVehicle(Long id, String registration, String model,
                                 String capacity, VehicleStatus status) {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setRegistrationNumber(registration);
        vehicle.setModel(model);
        vehicle.setCapacityKg(new BigDecimal(capacity));
        vehicle.setStatus(status);
        vehicle.setActive(true);
        return vehicle;
    }

    @Test
    void shouldFindAllActiveVehicles() {
        when(vehicleRepository.findByActiveTrue()).thenReturn(List.of(
                buildVehicle(1L, "AB-123-CD", "Renault Master", "1500.00", VehicleStatus.AVAILABLE),
                buildVehicle(2L, "IJ-789-KL", "Ford Transit", "1000.00", VehicleStatus.MAINTENANCE)
        ));

        List<VehicleResponse> responses = vehicleService.findAll();

        assertEquals(2, responses.size());
        assertEquals("AB-123-CD", responses.get(0).registrationNumber());
        assertEquals(VehicleStatus.MAINTENANCE, responses.get(1).status());
    }

    @Test
    void shouldFindAvailableVehicles() {
        when(vehicleRepository.findByStatusAndActiveTrue(VehicleStatus.AVAILABLE))
                .thenReturn(List.of(
                        buildVehicle(1L, "AB-123-CD", "Renault Master", "1500.00", VehicleStatus.AVAILABLE)
                ));

        List<VehicleResponse> responses = vehicleService.findAvailable();

        assertEquals(1, responses.size());
        assertEquals(VehicleStatus.AVAILABLE, responses.get(0).status());
    }

    @Test
    void shouldFindVehicleById() {
        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(
                buildVehicle(1L, "AB-123-CD", "Renault Master", "1500.00", VehicleStatus.AVAILABLE)
        ));

        VehicleResponse response = vehicleService.findById(1L);

        assertEquals(1L, response.id());
        assertEquals("AB-123-CD", response.registrationNumber());
        assertEquals("Renault Master", response.model());
        assertEquals(new BigDecimal("1500.00"), response.capacityKg());
        assertEquals(VehicleStatus.AVAILABLE, response.status());
    }

    @Test
    void shouldThrowExceptionWhenVehicleNotFound() {
        when(vehicleRepository.findByIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.findById(999L)
        );

        assertEquals("Vehicle with id 999 not found", exception.getMessage());
    }

    @Test
    void shouldCreateVehicle() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "MN-012-OP", "Peugeot Boxer", new BigDecimal("900.00")
        );

        when(vehicleRepository.existsByRegistrationNumber("MN-012-OP")).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
            Vehicle vehicle = invocation.getArgument(0);
            vehicle.setId(7L);
            return vehicle;
        });

        VehicleResponse response = vehicleService.create(request);

        assertEquals(7L, response.id());
        assertEquals("MN-012-OP", response.registrationNumber());
        assertEquals("Peugeot Boxer", response.model());
        assertEquals(new BigDecimal("900.00"), response.capacityKg());
        assertEquals(VehicleStatus.AVAILABLE, response.status());
    }

    @Test
    void shouldThrowExceptionWhenCreatingVehicleWithDuplicateRegistration() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "AB-123-CD", "Peugeot Boxer", new BigDecimal("900.00")
        );

        when(vehicleRepository.existsByRegistrationNumber("AB-123-CD")).thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> vehicleService.create(request)
        );

        assertEquals(
                "Vehicle with registration number AB-123-CD already exists",
                exception.getMessage()
        );
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void shouldUpdateVehicle() {
        Vehicle existing = buildVehicle(1L, "AB-123-CD", "Renault Master", "1500.00", VehicleStatus.AVAILABLE);

        UpdateVehicleRequest request = new UpdateVehicleRequest(
                "AB-999-ZZ", "Renault Trafic", new BigDecimal("1200.00"), VehicleStatus.MAINTENANCE
        );

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(existing));
        when(vehicleRepository.existsByRegistrationNumberAndIdNot("AB-999-ZZ", 1L)).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VehicleResponse response = vehicleService.update(1L, request);

        assertEquals(1L, response.id());
        assertEquals("AB-999-ZZ", response.registrationNumber());
        assertEquals("Renault Trafic", response.model());
        assertEquals(new BigDecimal("1200.00"), response.capacityKg());
        assertEquals(VehicleStatus.MAINTENANCE, response.status());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingVehicleNotFound() {
        UpdateVehicleRequest request = new UpdateVehicleRequest(
                "XX-000-XX", "Unknown", new BigDecimal("500.00"), VehicleStatus.AVAILABLE
        );

        when(vehicleRepository.findByIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.update(999L, request)
        );

        assertEquals("Vehicle with id 999 not found", exception.getMessage());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingVehicleWithDuplicateRegistration() {
        Vehicle existing = buildVehicle(1L, "AB-123-CD", "Renault Master", "1500.00", VehicleStatus.AVAILABLE);

        UpdateVehicleRequest request = new UpdateVehicleRequest(
                "EF-456-GH", "Renault Master", new BigDecimal("1500.00"), VehicleStatus.AVAILABLE
        );

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(existing));
        when(vehicleRepository.existsByRegistrationNumberAndIdNot("EF-456-GH", 1L)).thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> vehicleService.update(1L, request)
        );

        assertEquals(
                "Vehicle with registration number EF-456-GH already exists",
                exception.getMessage()
        );
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void shouldUpdateVehicleStatus() {
        Vehicle existing = buildVehicle(1L, "AB-123-CD", "Renault Master", "1500.00", VehicleStatus.AVAILABLE);

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(existing));
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VehicleResponse response = vehicleService.updateStatus(1L, VehicleStatus.IN_USE);

        assertEquals(VehicleStatus.IN_USE, response.status());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingStatusOfUnknownVehicle() {
        when(vehicleRepository.findByIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.updateStatus(999L, VehicleStatus.IN_USE)
        );
    }

    @Test
    void shouldSoftDeleteVehicle() {
        Vehicle existing = buildVehicle(1L, "AB-123-CD", "Renault Master", "1500.00", VehicleStatus.AVAILABLE);

        when(vehicleRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(existing));

        vehicleService.deleteById(1L);

        assertFalse(existing.isActive());
        verify(vehicleRepository).save(existing);
        verify(vehicleRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowExceptionWhenDeletingVehicleNotFound() {
        when(vehicleRepository.findByIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.deleteById(999L)
        );

        assertEquals("Vehicle with id 999 not found", exception.getMessage());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }
}