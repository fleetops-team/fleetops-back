package com.fleetops.delivery.service;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.customer.entity.Customer;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    private DeliveryService deliveryService;

    @BeforeEach
    void setUp() {
        deliveryService = new DeliveryService(
                deliveryRepository,
                orderRepository,
                driverRepository,
                vehicleRepository
        );
    }

    private Order buildOrder(Long id) {
        Customer customer = new Customer();
        customer.setName("Carrefour Paris");

        Order order = mock(Order.class);
        lenient().when(order.getId()).thenReturn(id);
        lenient().when(order.getCustomer()).thenReturn(customer);
        return order;
    }

    private Driver buildDriver(Long id) {
        Driver driver = mock(Driver.class);
        lenient().when(driver.getId()).thenReturn(id);
        lenient().when(driver.getFirstName()).thenReturn("Lucas");
        lenient().when(driver.getLastName()).thenReturn("Bernard");
        return driver;
    }

    private Vehicle buildVehicle(Long id) {
        Vehicle vehicle = mock(Vehicle.class);
        lenient().when(vehicle.getId()).thenReturn(id);
        lenient().when(vehicle.getRegistrationNumber()).thenReturn("AB-123-CD");
        return vehicle;
    }

    private Delivery buildDelivery(Long id, DeliveryStatus status) {
        Delivery delivery = new Delivery();
        delivery.setId(id);
        delivery.setOrder(buildOrder(1L));
        delivery.setDeliveryAddressId(5L);
        delivery.setStatus(status);
        delivery.setPlannedDate(LocalDate.now().plusDays(1));
        delivery.setTimeWindowStart(LocalTime.of(9, 0));
        delivery.setTimeWindowEnd(LocalTime.of(11, 0));
        return delivery;
    }

    private void stubSaveReturnsArgument() {
        when(deliveryRepository.save(any(Delivery.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void stubNoSchedulingConflict() {
        when(deliveryRepository.existsDriverConflict(any(), any(), any(), any(), any(), any()))
                .thenReturn(false);
        when(deliveryRepository.existsVehicleConflict(any(), any(), any(), any(), any(), any()))
                .thenReturn(false);
    }

    @Test
    void shouldFindDeliveryById() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));

        DeliveryResponse response = deliveryService.findById(1L);

        assertEquals(1L, response.id());
        assertEquals(1L, response.orderId());
        assertEquals("Carrefour Paris", response.customerName());
        assertEquals(DeliveryStatus.PENDING, response.status());
        assertNull(response.driverId());
    }

    @Test
    void shouldThrowExceptionWhenDeliveryNotFound() {
        when(deliveryRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> deliveryService.findById(999L)
        );

        assertEquals("Delivery with id 999 not found", exception.getMessage());
    }

    @Test
    void shouldFindAllDeliveries() {
        when(deliveryRepository.findAll()).thenReturn(List.of(
                buildDelivery(1L, DeliveryStatus.PENDING),
                buildDelivery(2L, DeliveryStatus.PLANNED)
        ));

        List<DeliveryResponse> responses = deliveryService.findAll(null, null);

        assertEquals(2, responses.size());
    }

    @Test
    void shouldFindDeliveriesByDriver() {
        when(deliveryRepository.findByDriverId(3L))
                .thenReturn(List.of(buildDelivery(1L, DeliveryStatus.PLANNED)));

        List<DeliveryResponse> responses = deliveryService.findAll(3L, null);

        assertEquals(1, responses.size());
        verify(deliveryRepository).findByDriverId(3L);
    }

    @Test
    void shouldFindDeliveriesByStatus() {
        when(deliveryRepository.findByStatus(DeliveryStatus.FAILED))
                .thenReturn(List.of(buildDelivery(1L, DeliveryStatus.FAILED)));

        List<DeliveryResponse> responses = deliveryService.findAll(null, DeliveryStatus.FAILED);

        assertEquals(DeliveryStatus.FAILED, responses.get(0).status());
    }

    @Test
    void shouldFindDeliveriesByDriverAndStatus() {
        when(deliveryRepository.findByDriverIdAndStatus(3L, DeliveryStatus.PLANNED))
                .thenReturn(List.of(buildDelivery(1L, DeliveryStatus.PLANNED)));

        List<DeliveryResponse> responses = deliveryService.findAll(3L, DeliveryStatus.PLANNED);

        assertEquals(1, responses.size());
    }

    @Test
    void shouldCreateDeliveryWithPendingStatus() {
        CreateDeliveryRequest request = new CreateDeliveryRequest(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        when(orderRepository.findById(1L)).thenReturn(Optional.of(buildOrder(1L)));
        when(deliveryRepository.isOrderConfirmed(1L)).thenReturn(true);
        when(deliveryRepository.existsByOrderId(1L)).thenReturn(false);
        when(deliveryRepository.findFirstAddressIdByOrderId(1L)).thenReturn(Optional.of(5L));
        stubSaveReturnsArgument();

        DeliveryResponse response = deliveryService.create(request);

        assertEquals(DeliveryStatus.PENDING, response.status());
        assertEquals(5L, response.deliveryAddressId());
        assertEquals(1L, response.orderId());

        ArgumentCaptor<Delivery> captor = ArgumentCaptor.forClass(Delivery.class);
        verify(deliveryRepository).save(captor.capture());
        assertNull(captor.getValue().getDriver());
        assertNull(captor.getValue().getVehicle());
    }

    @Test
    void shouldThrowExceptionWhenCreatingDeliveryForUnknownOrder() {
        CreateDeliveryRequest request = new CreateDeliveryRequest(
                999L,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> deliveryService.create(request)
        );

        assertEquals("Order with id 999 not found", exception.getMessage());
        verify(deliveryRepository, never()).save(any(Delivery.class));
    }

    @Test
    void shouldRejectDeliveryWhenOrderIsNotConfirmed() {
        CreateDeliveryRequest request = new CreateDeliveryRequest(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        when(orderRepository.findById(1L)).thenReturn(Optional.of(buildOrder(1L)));
        when(deliveryRepository.isOrderConfirmed(1L)).thenReturn(false);

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.create(request)
        );

        assertEquals("Order with id 1 must be CONFIRMED to be delivered", exception.getMessage());
        verify(deliveryRepository, never()).save(any(Delivery.class));
    }

    @Test
    void shouldRejectDeliveryWhenOrderAlreadyHasOne() {
        CreateDeliveryRequest request = new CreateDeliveryRequest(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        when(orderRepository.findById(1L)).thenReturn(Optional.of(buildOrder(1L)));
        when(deliveryRepository.isOrderConfirmed(1L)).thenReturn(true);
        when(deliveryRepository.existsByOrderId(1L)).thenReturn(true);

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.create(request)
        );

        assertEquals("A delivery already exists for order with id 1", exception.getMessage());
    }

    @Test
    void shouldRejectDeliveryWhenCustomerHasNoAddress() {
        CreateDeliveryRequest request = new CreateDeliveryRequest(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        when(orderRepository.findById(1L)).thenReturn(Optional.of(buildOrder(1L)));
        when(deliveryRepository.isOrderConfirmed(1L)).thenReturn(true);
        when(deliveryRepository.existsByOrderId(1L)).thenReturn(false);
        when(deliveryRepository.findFirstAddressIdByOrderId(1L)).thenReturn(Optional.empty());

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.create(request)
        );

        assertEquals("No delivery address found for order with id 1", exception.getMessage());
    }

    @Test
    void shouldAssignDriverAndVehicleAndPlanDelivery() {
        Delivery delivery = buildDelivery(1L, DeliveryStatus.PENDING);

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(driverRepository.findById(2L)).thenReturn(Optional.of(buildDriver(2L)));
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(buildVehicle(3L)));
        when(deliveryRepository.isDriverAvailable(2L)).thenReturn(true);
        when(deliveryRepository.isVehicleAvailable(3L)).thenReturn(true);
        stubNoSchedulingConflict();
        stubSaveReturnsArgument();

        DeliveryResponse response = deliveryService.assign(1L, new AssignDeliveryRequest(2L, 3L));

        assertEquals(DeliveryStatus.PLANNED, response.status());
        assertEquals(2L, response.driverId());
        assertEquals("Lucas Bernard", response.driverName());
        assertEquals(3L, response.vehicleId());
        assertEquals("AB-123-CD", response.vehicleRegistrationNumber());
    }

    @Test
    void shouldRejectAssignmentWhenDriverIsNotAvailable() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));
        when(driverRepository.findById(2L)).thenReturn(Optional.of(buildDriver(2L)));
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(buildVehicle(3L)));
        when(deliveryRepository.isDriverAvailable(2L)).thenReturn(false);

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.assign(1L, new AssignDeliveryRequest(2L, 3L))
        );

        assertEquals("Driver with id 2 is not available", exception.getMessage());
        verify(deliveryRepository, never()).save(any(Delivery.class));
    }

    @Test
    void shouldRejectAssignmentWhenVehicleIsNotAvailable() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));
        when(driverRepository.findById(2L)).thenReturn(Optional.of(buildDriver(2L)));
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(buildVehicle(3L)));
        when(deliveryRepository.isDriverAvailable(2L)).thenReturn(true);
        when(deliveryRepository.isVehicleAvailable(3L)).thenReturn(false);

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.assign(1L, new AssignDeliveryRequest(2L, 3L))
        );

        assertEquals("Vehicle with id 3 is not available", exception.getMessage());
    }

    @Test
    void shouldRejectAssignmentWhenDriverAlreadyHasADeliveryInTheSameTimeWindow() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));
        when(driverRepository.findById(2L)).thenReturn(Optional.of(buildDriver(2L)));
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(buildVehicle(3L)));
        when(deliveryRepository.isDriverAvailable(2L)).thenReturn(true);
        when(deliveryRepository.isVehicleAvailable(3L)).thenReturn(true);
        when(deliveryRepository.existsDriverConflict(any(), any(), any(), any(), any(), any()))
                .thenReturn(true);

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.assign(1L, new AssignDeliveryRequest(2L, 3L))
        );

        assertEquals("The driver already has a delivery in this time window", exception.getMessage());
    }

    @Test
    void shouldRejectAssignmentWhenVehicleAlreadyHasADeliveryInTheSameTimeWindow() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));
        when(driverRepository.findById(2L)).thenReturn(Optional.of(buildDriver(2L)));
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(buildVehicle(3L)));
        when(deliveryRepository.isDriverAvailable(2L)).thenReturn(true);
        when(deliveryRepository.isVehicleAvailable(3L)).thenReturn(true);
        when(deliveryRepository.existsDriverConflict(any(), any(), any(), any(), any(), any()))
                .thenReturn(false);
        when(deliveryRepository.existsVehicleConflict(any(), any(), any(), any(), any(), any()))
                .thenReturn(true);

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.assign(1L, new AssignDeliveryRequest(2L, 3L))
        );

        assertEquals("The vehicle already has a delivery in this time window", exception.getMessage());
    }

    @Test
    void shouldRejectAssignmentWhenDeliveryIsAlreadyDelivered() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.DELIVERED)));

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.assign(1L, new AssignDeliveryRequest(2L, 3L))
        );

        assertEquals("Only PENDING or PLANNED deliveries can be assigned", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenAssigningUnknownDriver() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));
        when(driverRepository.findById(2L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> deliveryService.assign(1L, new AssignDeliveryRequest(2L, 3L))
        );

        assertEquals("Driver with id 2 not found", exception.getMessage());
    }

    @Test
    void shouldStartPlannedDelivery() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PLANNED)));
        stubSaveReturnsArgument();

        DeliveryResponse response = deliveryService.changeStatus(
                1L, new ChangeDeliveryStatusRequest(DeliveryStatus.IN_PROGRESS));

        assertEquals(DeliveryStatus.IN_PROGRESS, response.status());
    }

    @Test
    void shouldRecordDeliveredAtWhenDeliveryIsDelivered() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.IN_PROGRESS)));
        stubSaveReturnsArgument();

        DeliveryResponse response = deliveryService.changeStatus(
                1L, new ChangeDeliveryStatusRequest(DeliveryStatus.DELIVERED));

        assertEquals(DeliveryStatus.DELIVERED, response.status());
        assertNotNull(response.deliveredAt());
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.changeStatus(
                        1L, new ChangeDeliveryStatusRequest(DeliveryStatus.DELIVERED))
        );

        assertEquals(
                "Cannot change delivery status from PENDING to DELIVERED",
                exception.getMessage()
        );
        verify(deliveryRepository, never()).save(any(Delivery.class));
    }

    @Test
    void shouldClearAssignmentWhenDeliveryGoesBackToPending() {
        Delivery delivery = buildDelivery(1L, DeliveryStatus.PLANNED);
        delivery.setDriver(buildDriver(2L));
        delivery.setVehicle(buildVehicle(3L));

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        stubSaveReturnsArgument();

        DeliveryResponse response = deliveryService.changeStatus(
                1L, new ChangeDeliveryStatusRequest(DeliveryStatus.PENDING));

        assertEquals(DeliveryStatus.PENDING, response.status());
        assertNull(response.driverId());
        assertNull(response.vehicleId());
    }

    @Test
    void shouldUpdateScheduleOfPendingDelivery() {
        LocalDate newDate = LocalDate.now().plusDays(3);

        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.PENDING)));
        stubSaveReturnsArgument();

        DeliveryResponse response = deliveryService.updateSchedule(
                1L, new UpdateDeliveryRequest(newDate, LocalTime.of(14, 0), LocalTime.of(16, 0)));

        assertEquals(newDate, response.plannedDate());
        assertEquals(LocalTime.of(14, 0), response.timeWindowStart());
        assertEquals(LocalTime.of(16, 0), response.timeWindowEnd());
    }

    @Test
    void shouldRejectScheduleUpdateWhenDeliveryIsDelivered() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.DELIVERED)));

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.updateSchedule(
                        1L,
                        new UpdateDeliveryRequest(
                                LocalDate.now().plusDays(3), LocalTime.of(14, 0), LocalTime.of(16, 0))
                )
        );

        assertEquals("Only PENDING or PLANNED deliveries can be rescheduled", exception.getMessage());
    }

    @Test
    void shouldDeletePendingDelivery() {
        Delivery delivery = buildDelivery(1L, DeliveryStatus.PENDING);

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));

        deliveryService.deleteById(1L);

        verify(deliveryRepository).delete(delivery);
    }

    @Test
    void shouldRejectDeletionWhenDeliveryIsInProgress() {
        when(deliveryRepository.findById(1L))
                .thenReturn(Optional.of(buildDelivery(1L, DeliveryStatus.IN_PROGRESS)));

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> deliveryService.deleteById(1L)
        );

        assertEquals(
                "A delivery that is in progress or delivered cannot be deleted",
                exception.getMessage()
        );
        verify(deliveryRepository, never()).delete(any(Delivery.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingUnknownDelivery() {
        when(deliveryRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> deliveryService.deleteById(999L)
        );

        assertEquals("Delivery with id 999 not found", exception.getMessage());
    }
}
