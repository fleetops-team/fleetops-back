package com.fleetops.delivery.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fleetops.delivery.entity.Delivery;
import com.fleetops.delivery.entity.DeliveryStatus;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    boolean existsByOrderId(Long orderId);

    List<Delivery> findByDriverId(Long driverId);

    List<Delivery> findByStatus(DeliveryStatus status);

    List<Delivery> findByDriverIdAndStatus(Long driverId, DeliveryStatus status);

    @Query("""
            select case when count(d) > 0 then true else false end
            from Delivery d
            where d.driver.id = :driverId
              and d.id <> :deliveryId
              and d.plannedDate = :plannedDate
              and d.status in :activeStatuses
              and d.timeWindowStart < :windowEnd
              and d.timeWindowEnd > :windowStart
            """)
    boolean existsDriverConflict(
            @Param("driverId") Long driverId,
            @Param("deliveryId") Long deliveryId,
            @Param("plannedDate") LocalDate plannedDate,
            @Param("activeStatuses") List<DeliveryStatus> activeStatuses,
            @Param("windowStart") LocalTime windowStart,
            @Param("windowEnd") LocalTime windowEnd
    );

    @Query("""
            select case when count(d) > 0 then true else false end
            from Delivery d
            where d.vehicle.id = :vehicleId
              and d.id <> :deliveryId
              and d.plannedDate = :plannedDate
              and d.status in :activeStatuses
              and d.timeWindowStart < :windowEnd
              and d.timeWindowEnd > :windowStart
            """)
    boolean existsVehicleConflict(
            @Param("vehicleId") Long vehicleId,
            @Param("deliveryId") Long deliveryId,
            @Param("plannedDate") LocalDate plannedDate,
            @Param("activeStatuses") List<DeliveryStatus> activeStatuses,
            @Param("windowStart") LocalTime windowStart,
            @Param("windowEnd") LocalTime windowEnd
    );

    @Query(value = "select count(*) > 0 from orders where id = :orderId and status = 'CONFIRMED'",
            nativeQuery = true)
    boolean isOrderConfirmed(@Param("orderId") Long orderId);

    @Query(value = "select count(*) > 0 from drivers where id = :driverId and available = true and active = true",
            nativeQuery = true)
    boolean isDriverAvailable(@Param("driverId") Long driverId);

    @Query(value = "select count(*) > 0 from vehicles where id = :vehicleId and status = 'AVAILABLE' and active = true",
            nativeQuery = true)
    boolean isVehicleAvailable(@Param("vehicleId") Long vehicleId);

    @Query(value = """
            select a.id from addresses a
            where a.customer_id = (select o.customer_id from orders o where o.id = :orderId)
            order by a.id
            limit 1
            """, nativeQuery = true)
    Optional<Long> findFirstAddressIdByOrderId(@Param("orderId") Long orderId);

    @Query(value = """
        SELECT COUNT(*) > 0
        FROM route_stops
        WHERE delivery_id = :deliveryId
        """, nativeQuery = true)
     boolean existsInRoute(@Param("deliveryId") Long deliveryId);
}
