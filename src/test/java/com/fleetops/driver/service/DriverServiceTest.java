package com.fleetops.driver.service;

import com.fleetops.common.exception.DuplicateResourceException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.driver.dto.CreateDriverRequest;
import com.fleetops.driver.dto.DriverResponse;
import com.fleetops.driver.dto.UpdateDriverRequest;
import com.fleetops.driver.entity.Driver;
import com.fleetops.driver.repository.DriverRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    private DriverService driverService;

    @BeforeEach
    void setUp() {
        driverService = new DriverService(driverRepository);
    }

    private Driver buildDriver(Long id, String firstName, String lastName,
                               String licenseNumber, boolean available) {
        Driver driver = new Driver();
        driver.setId(id);
        driver.setFirstName(firstName);
        driver.setLastName(lastName);
        driver.setPhone("0611111111");
        driver.setLicenseNumber(licenseNumber);
        driver.setAvailable(available);
        driver.setActive(true);
        return driver;
    }

    @Test
    void shouldFindAllActiveDrivers() {
        when(driverRepository.findByActiveTrue()).thenReturn(List.of(
                buildDriver(1L, "Lucas", "Bernard", "DRV-001", true),
                buildDriver(2L, "Emma", "Robert", "DRV-002", false)
        ));

        List<DriverResponse> responses = driverService.findAll();

        assertEquals(2, responses.size());
        assertEquals("Lucas", responses.get(0).firstName());
        assertEquals("Emma", responses.get(1).firstName());
    }

    @Test
    void shouldFindAvailableDrivers() {
        when(driverRepository.findByAvailableTrueAndActiveTrue()).thenReturn(List.of(
                buildDriver(1L, "Lucas", "Bernard", "DRV-001", true)
        ));

        List<DriverResponse> responses = driverService.findAvailable();

        assertEquals(1, responses.size());
        assertTrue(responses.get(0).available());
    }

    @Test
    void shouldFindDriverById() {
        when(driverRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(buildDriver(1L, "Lucas", "Bernard", "DRV-001", true)));

        DriverResponse response = driverService.findById(1L);

        assertEquals(1L, response.id());
        assertEquals("Lucas", response.firstName());
        assertEquals("Bernard", response.lastName());
        assertEquals("0611111111", response.phone());
        assertEquals("DRV-001", response.licenseNumber());
        assertTrue(response.available());
    }

    @Test
    void shouldThrowExceptionWhenDriverNotFound() {
        when(driverRepository.findByIdAndActiveTrue(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> driverService.findById(999L)
        );

        assertEquals("Driver with id 999 not found", exception.getMessage());
    }

    @Test
    void shouldCreateDriver() {
        CreateDriverRequest request = new CreateDriverRequest(
                "Hugo", "Petit", "0633333333", "DRV-003"
        );

        when(driverRepository.existsByLicenseNumber("DRV-003")).thenReturn(false);
        when(driverRepository.save(any(Driver.class))).thenAnswer(invocation -> {
            Driver driver = invocation.getArgument(0);
            driver.setId(5L);
            return driver;
        });

        DriverResponse response = driverService.create(request);

        assertEquals(5L, response.id());
        assertEquals("Hugo", response.firstName());
        assertEquals("Petit", response.lastName());
        assertEquals("0633333333", response.phone());
        assertEquals("DRV-003", response.licenseNumber());
        assertTrue(response.available());
    }

    @Test
    void shouldThrowExceptionWhenCreatingDriverWithDuplicateLicense() {
        CreateDriverRequest request = new CreateDriverRequest(
                "Hugo", "Petit", "0633333333", "DRV-001"
        );

        when(driverRepository.existsByLicenseNumber("DRV-001")).thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> driverService.create(request)
        );

        assertEquals(
                "Driver with license number DRV-001 already exists",
                exception.getMessage()
        );
        verify(driverRepository, never()).save(any(Driver.class));
    }

    @Test
    void shouldUpdateDriver() {
        Driver existing = buildDriver(1L, "Lucas", "Bernard", "DRV-001", true);

        UpdateDriverRequest request = new UpdateDriverRequest(
                "Lucas", "Martin", "0699999999", "DRV-009", false
        );

        when(driverRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(existing));
        when(driverRepository.existsByLicenseNumberAndIdNot("DRV-009", 1L))
                .thenReturn(false);
        when(driverRepository.save(any(Driver.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DriverResponse response = driverService.update(1L, request);

        assertEquals(1L, response.id());
        assertEquals("Martin", response.lastName());
        assertEquals("0699999999", response.phone());
        assertEquals("DRV-009", response.licenseNumber());
        assertFalse(response.available());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingDriverNotFound() {
        UpdateDriverRequest request = new UpdateDriverRequest(
                "Unknown", "Driver", "0600000000", "DRV-999", true
        );

        when(driverRepository.findByIdAndActiveTrue(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> driverService.update(999L, request)
        );

        assertEquals("Driver with id 999 not found", exception.getMessage());
        verify(driverRepository, never()).save(any(Driver.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingDriverWithDuplicateLicense() {
        Driver existing = buildDriver(1L, "Lucas", "Bernard", "DRV-001", true);

        UpdateDriverRequest request = new UpdateDriverRequest(
                "Lucas", "Bernard", "0611111111", "DRV-002", true
        );

        when(driverRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(existing));
        when(driverRepository.existsByLicenseNumberAndIdNot("DRV-002", 1L))
                .thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> driverService.update(1L, request)
        );

        assertEquals(
                "Driver with license number DRV-002 already exists",
                exception.getMessage()
        );
        verify(driverRepository, never()).save(any(Driver.class));
    }

    @Test
    void shouldUpdateDriverAvailability() {
        Driver existing = buildDriver(1L, "Lucas", "Bernard", "DRV-001", true);

        when(driverRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(existing));
        when(driverRepository.save(any(Driver.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DriverResponse response = driverService.updateAvailability(1L, false);

        assertFalse(response.available());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingAvailabilityOfUnknownDriver() {
        when(driverRepository.findByIdAndActiveTrue(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> driverService.updateAvailability(999L, true)
        );
    }

    @Test
    void shouldSoftDeleteDriver() {
        Driver existing = buildDriver(1L, "Lucas", "Bernard", "DRV-001", true);

        when(driverRepository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(existing));

        driverService.deleteById(1L);

        assertFalse(existing.isActive());
        assertFalse(existing.isAvailable());
        verify(driverRepository).save(existing);
        verify(driverRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowExceptionWhenDeletingDriverNotFound() {
        when(driverRepository.findByIdAndActiveTrue(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> driverService.deleteById(999L)
        );

        assertEquals("Driver with id 999 not found", exception.getMessage());
        verify(driverRepository, never()).save(any(Driver.class));
    }
}