
package com.fleetops.order.repository;

import com.fleetops.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM deliveries
                WHERE order_id = :orderId
            )
            """, nativeQuery = true)
    boolean hasDelivery(@Param("orderId") Long orderId);

    boolean existsByCustomerId(Long customerId);
}
