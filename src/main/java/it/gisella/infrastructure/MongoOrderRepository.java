package it.gisella.infrastructure;

import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.repository.OrderStorageInterface;
import it.gisella.infrastructure.mongo.dto.MongoOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Repository("firstImpl")
public class MongoOrderRepository implements OrderStorageInterface  {

    private static final String COLLECTION_NAME = "orders";
    private final MongoTemplate mongoTemplate;

    @Autowired
    public MongoOrderRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Order save(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order cannot be null");
        }

        MongoOrder mongoOrder = mongoTemplate.save( MongoOrder.fromOrder(order), COLLECTION_NAME);
        return mongoOrder.toOrder();
    }

    @Override
    public void delete(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId cannot be null or blank");
        }
        Query query = new Query(Criteria.where("id").is(orderId));
        mongoTemplate.remove(query, MongoOrder.class);
    }

    @Override
    public Order getOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return null;
        }
        MongoOrder found =         mongoTemplate.findById(orderId, MongoOrder.class);

        return found != null ? found.toOrder() : null;
    }

    @Override
    public List<Order> findByStatusAndDateRange(OrderStatus status, Instant startDate) {
        if (startDate == null) {
            startDate = Instant.now();
        }

        Criteria criteria = new Criteria()
                .andOperator(
                        Criteria.where("status").is(status),
                        Criteria.where("createdAt").gte(startDate)
                );

        Query query = new Query(criteria)
                .with(Sort.by(Sort.Direction.ASC, "createdAt"));

        List<MongoOrder> orderList=mongoTemplate.find(query, MongoOrder.class);
        return orderList.stream().map(MongoOrder::toOrder).toList();
    }

    @Override
    public Optional<Order> findNextByStatus(OrderStatus status) {
        Query query = new Query(Criteria.where("status").is(status))
                .with(Sort.by(Sort.Direction.ASC, "createdAt"))
                .limit(1);
        MongoOrder mo = mongoTemplate.findOne(query, MongoOrder.class);
        return Optional.ofNullable(mo).map(MongoOrder::toOrder);
    }


    @Override
    public Long countPrecedingOrders(Instant orderCreatedAt) {
        Criteria criteria = new Criteria().andOperator(
                Criteria.where("createdAt").lt(orderCreatedAt),
                Criteria.where("status").ne(OrderStatus.READY)
        );

        Query query = new Query(criteria);
        return mongoTemplate.count(query, MongoOrder.class);
    }

    /**
     * @param customerName
     * @return
     */
    @Override
    public Page<Order> getList(String customerName, Pageable pageable) {
        Criteria criteria = Criteria.where("customer.name").is(customerName);
        Query query = new Query(criteria).with(pageable);
        List<MongoOrder> orders = mongoTemplate.find(query, MongoOrder.class);

        long total = mongoTemplate.count(new Query(criteria), MongoOrder.class);

        return new PageImpl<Order>(orders.stream().map(MongoOrder::toOrder).toList(), pageable, total);
    }
}
