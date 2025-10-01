package it.gisella.infrastructure;

import it.gisella.domain.model.OrderStatus;
import it.gisella.infrastructure.mongo.dto.MongoOrder;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ClassicMongoOrderRepository extends MongoRepository<MongoOrder, String> {

    @Nullable
    MongoOrder getOrderById(String orderId);
    List<MongoOrder> findByStatusAndCreatedAtAfterOrderByCreatedAtAsc(OrderStatus status, Instant createdAt);
    MongoOrder findFirstByStatusOrderByCreatedAt(OrderStatus status);
    Long countByCreatedAtLessThanAndStatusNot(Instant orderCreatedAt,OrderStatus status);
    Page<MongoOrder> findAllByCustomer_Name(String customerName,Pageable pageable);

}
