package it.gisella.domain.repository;

import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import jakarta.annotation.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OrderStorageInterface {
    Order save(Order order);
    void delete(String orderId);
    Order getOrder(String orderId);
    List<Order> findByStatusAndDateRange(OrderStatus status, @Nullable Instant startDate);
    Optional<Order> findNextByStatus(OrderStatus status);
    Long countPrecedingOrders(Instant orderCreatedAt);
}
