package com.fleetops.driver.repository;

import com.fleetops.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    List<Driver> findByActiveTrue();

    Optional<Driver> findByIdAndActiveTrue(Long id);

    List<Driver> findByAvailableTrueAndActiveTrue();

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);
}