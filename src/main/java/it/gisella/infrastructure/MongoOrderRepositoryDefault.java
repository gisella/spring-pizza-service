package it.gisella.infrastructure;

import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.repository.OrderStorageInterface;
import it.gisella.infrastructure.mongo.dto.MongoOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Repository("mongoStandard")
public class MongoOrderRepositoryDefault implements OrderStorageInterface  {

    private final ClassicMongoOrderRepository repositoryCustom;

    @Autowired
    public MongoOrderRepositoryDefault(ClassicMongoOrderRepository repositoryCustom) {
        this.repositoryCustom=repositoryCustom;
    }

    @Override
    public Order save(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order cannot be null");
        }

    MongoOrder mongoOrder = repositoryCustom.save(MongoOrder.fromOrder(order));
    return mongoOrder.toOrder();
    }

    @Override
    public void delete(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId cannot be null or blank");
        }
    this.repositoryCustom.deleteById(orderId);
    }

    @Override
    public Order getOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return null;
        }
        MongoOrder found =          this.repositoryCustom.getOrderById(orderId);
        return found != null ? found.toOrder() : null;

    }

    @Override
    public List<Order> findByStatusAndDateRange(OrderStatus status, Instant startDate) {
        if (startDate == null) {
            startDate = Instant.now();
        }
        return this.repositoryCustom.findByStatusAndCreatedAtAfterOrderByCreatedAtAsc(status, startDate).stream().map(MongoOrder::toOrder).toList();
    }

    @Override
    public Optional<Order> findNextByStatus(OrderStatus status) {
        MongoOrder mo=this.repositoryCustom.findFirstByStatusOrderByCreatedAt(status);
        return Optional.ofNullable(mo).map(MongoOrder::toOrder);
    }


    @Override
    public Long countPrecedingOrders(Instant orderCreatedAt) {
        return this.repositoryCustom.countByCreatedAtLessThanAndStatusNot(orderCreatedAt, OrderStatus.READY);
    }

    @Override
    public Page<Order> getList(String customerName, Pageable pageable) {
        Page<MongoOrder> orders=this.repositoryCustom.findAllByCustomer_Name(customerName, pageable);
        return orders.map(MongoOrder::toOrder);
    }

}
