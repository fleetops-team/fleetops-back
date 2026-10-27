package com.fleetops.vehicle.repository;

import com.fleetops.vehicle.entity.Vehicle;
import com.fleetops.vehicle.entity.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByActiveTrue();

    Optional<Vehicle> findByIdAndActiveTrue(Long id);

    List<Vehicle> findByStatusAndActiveTrue(VehicleStatus status);

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumberAndIdNot(String registrationNumber, Long id);
}