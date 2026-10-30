package com.fleetops.delivery.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.delivery.dto.AssignDeliveryRequest;
import com.fleetops.delivery.dto.ChangeDeliveryStatusRequest;
import com.fleetops.delivery.dto.CreateDeliveryRequest;
import com.fleetops.delivery.dto.DeliveryResponse;
import com.fleetops.delivery.dto.UpdateDeliveryRequest;
import com.fleetops.delivery.entity.Delivery;
import com.fleetops.delivery.entity.DeliveryStatus;
import com.fleetops.delivery.repository.DeliveryRepository;
import com.fleetops.driver.entity.Driver;
import com.fleetops.driver.repository.DriverRepository;
import com.fleetops.order.entity.Order;
import com.fleetops.order.repository.OrderRepository;
import com.fleetops.vehicle.entity.Vehicle;
import com.fleetops.vehicle.repository.VehicleRepository;

@Service
@Transactional
public class DeliveryService {

    private static final List<DeliveryStatus> ACTIVE_STATUSES = List.of(
            DeliveryStatus.PLANNED,
            DeliveryStatus.IN_PROGRESS
    );

    private static final Map<DeliveryStatus, Set<DeliveryStatus>> ALLOWED_TRANSITIONS = Map.of(
            DeliveryStatus.PENDING, Set.<DeliveryStatus>of(),
            DeliveryStatus.PLANNED, Set.of(DeliveryStatus.IN_PROGRESS, DeliveryStatus.PENDING),
            DeliveryStatus.IN_PROGRESS, Set.of(DeliveryStatus.DELIVERED, DeliveryStatus.FAILED),
            DeliveryStatus.FAILED, Set.of(DeliveryStatus.PENDING),
            DeliveryStatus.DELIVERED, Set.<DeliveryStatus>of()
    );

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            OrderRepository orderRepository,
            DriverRepository driverRepository,
            VehicleRepository vehicleRepository
    ) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> findAll(Long driverId, DeliveryStatus status) {
        List<Delivery> deliveries;

        if (driverId != null && status != null) {
            deliveries = deliveryRepository.findByDriverIdAndStatus(driverId, status);
        } else if (driverId != null) {
            deliveries = deliveryRepository.findByDriverId(driverId);
        } else if (status != null) {
            deliveries = deliveryRepository.findByStatus(status);
        } else {
            deliveries = deliveryRepository.findAll();
        }

        return deliveries.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeliveryResponse findById(Long id) {
        return toResponse(getDeliveryOrThrow(id));
    }

    public DeliveryResponse create(CreateDeliveryRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order with id " + request.orderId() + " not found"
                ));

        if (!deliveryRepository.isOrderConfirmed(order.getId())) {
            throw new BusinessRuleException(
                    "Order with id " + request.orderId() + " must be CONFIRMED to be delivered"
            );
        }

        if (deliveryRepository.existsByOrderId(order.getId())) {
            throw new BusinessRuleException(
                    "A delivery already exists for order with id " + request.orderId()
            );
        }

        Long deliveryAddressId = deliveryRepository.findFirstAddressIdByOrderId(order.getId())
                .orElseThrow(() -> new BusinessRuleException(
                        "No delivery address found for order with id " + request.orderId()
                ));

        Delivery delivery = new Delivery();
        delivery.setOrder(order);
        delivery.setDeliveryAddressId(deliveryAddressId);
        delivery.setStatus(DeliveryStatus.PENDING);
        delivery.setPlannedDate(request.plannedDate());
        delivery.setTimeWindowStart(request.timeWindowStart());
        delivery.setTimeWindowEnd(request.timeWindowEnd());

        return toResponse(deliveryRepository.save(delivery));
    }

    public DeliveryResponse updateSchedule(Long id, UpdateDeliveryRequest request) {
        Delivery delivery = getDeliveryOrThrow(id);

        if (delivery.getStatus() != DeliveryStatus.PENDING
                && delivery.getStatus() != DeliveryStatus.PLANNED) {
            throw new BusinessRuleException(
                    "Only PENDING or PLANNED deliveries can be rescheduled"
            );
        }

        delivery.setPlannedDate(request.plannedDate());
        delivery.setTimeWindowStart(request.timeWindowStart());
        delivery.setTimeWindowEnd(request.timeWindowEnd());

        assertNoSchedulingConflict(delivery);

        return toResponse(deliveryRepository.save(delivery));
    }

    public DeliveryResponse assign(Long id, AssignDeliveryRequest request) {
        Delivery delivery = getDeliveryOrThrow(id);

        if (delivery.getStatus() != DeliveryStatus.PENDING
                && delivery.getStatus() != DeliveryStatus.PLANNED) {
            throw new BusinessRuleException(
                    "Only PENDING or PLANNED deliveries can be assigned"
            );
        }

        Driver driver = driverRepository.findById(request.driverId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Driver with id " + request.driverId() + " not found"
                ));

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle with id " + request.vehicleId() + " not found"
                ));

        if (!deliveryRepository.isDriverAvailable(driver.getId())) {
            throw new BusinessRuleException(
                    "Driver with id " + request.driverId() + " is not available"
            );
        }

        if (!deliveryRepository.isVehicleAvailable(vehicle.getId())) {
            throw new BusinessRuleException(
                    "Vehicle with id " + request.vehicleId() + " is not available"
            );
        }

        delivery.setDriver(driver);
        delivery.setVehicle(vehicle);

        assertNoSchedulingConflict(delivery);

        delivery.setStatus(DeliveryStatus.PLANNED);

        return toResponse(deliveryRepository.save(delivery));
    }

    public DeliveryResponse changeStatus(Long id, ChangeDeliveryStatusRequest request) {
        Delivery delivery = getDeliveryOrThrow(id);
        DeliveryStatus currentStatus = delivery.getStatus();
        DeliveryStatus newStatus = request.status();

        if (!ALLOWED_TRANSITIONS.get(currentStatus).contains(newStatus)) {
            throw new BusinessRuleException(
                    "Cannot change delivery status from " + currentStatus + " to " + newStatus
            );
        }

        if (newStatus == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(LocalDateTime.now());
        }

        if (newStatus == DeliveryStatus.PENDING) {
            delivery.setDriver(null);
            delivery.setVehicle(null);
            delivery.setDeliveredAt(null);
        }

        delivery.setStatus(newStatus);

        return toResponse(deliveryRepository.save(delivery));
    }

    public void deleteById(Long id) {
        Delivery delivery = getDeliveryOrThrow(id);

        if (delivery.getStatus() == DeliveryStatus.IN_PROGRESS
                || delivery.getStatus() == DeliveryStatus.DELIVERED) {
                throw new BusinessRuleException(
                        "A delivery that is in progress or delivered cannot be deleted"
                );
        }

        if (deliveryRepository.existsInRoute(id)) {
                throw new BusinessRuleException(
                        "Cannot delete delivery because it is assigned to a route"
                );
        }

        deliveryRepository.delete(delivery);
        }

    private Delivery getDeliveryOrThrow(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery with id " + id + " not found"
                ));
    }

    private void assertNoSchedulingConflict(Delivery delivery) {
        if (delivery.getDriver() != null
                && deliveryRepository.existsDriverConflict(
                delivery.getDriver().getId(),
                delivery.getId(),
                delivery.getPlannedDate(),
                ACTIVE_STATUSES,
                delivery.getTimeWindowStart(),
                delivery.getTimeWindowEnd()
        )) {
            throw new BusinessRuleException(
                    "The driver already has a delivery in this time window"
            );
        }

        if (delivery.getVehicle() != null
                && deliveryRepository.existsVehicleConflict(
                delivery.getVehicle().getId(),
                delivery.getId(),
                delivery.getPlannedDate(),
                ACTIVE_STATUSES,
                delivery.getTimeWindowStart(),
                delivery.getTimeWindowEnd()
        )) {
            throw new BusinessRuleException(
                    "The vehicle already has a delivery in this time window"
            );
        }
    }

    private DeliveryResponse toResponse(Delivery delivery) {
        Order order = delivery.getOrder();
        Driver driver = delivery.getDriver();
        Vehicle vehicle = delivery.getVehicle();

        return new DeliveryResponse(
                delivery.getId(),
                order.getId(),
                order.getCustomer().getName(),
                delivery.getDeliveryAddressId(),
                driver != null ? driver.getId() : null,
                driver != null ? driver.getFirstName() + " " + driver.getLastName() : null,
                vehicle != null ? vehicle.getId() : null,
                vehicle != null ? vehicle.getRegistrationNumber() : null,
                delivery.getStatus(),
                delivery.getPlannedDate(),
                delivery.getTimeWindowStart(),
                delivery.getTimeWindowEnd(),
                delivery.getDeliveredAt()
        );
    }
}
