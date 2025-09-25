package it.gisella.infrastructure;

import it.gisella.domain.model.Customer;
import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class MongoOrderRepositoryIT {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0.14");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getConnectionString);
    }

    @Autowired
    private MongoOrderRepository repository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void clean() {
        mongoTemplate.dropCollection("orders");
    }

    private Order newOrder(String id, Instant createdAt, OrderStatus status) {
        return Order.builder()
                .withId(id)
                .withCreatedAt(createdAt)
                .withCustomer(Customer.builder().name("Mario").phone("123").build())
                .withProducts(List.of(Product.builder().withId("p1").withName("Margherita").withPrice(5.0).withQuantity(1).build()))
                .withStatus(status)
                .withNote("test")
                .build();
    }

    @Test
    void save_and_getOrder_roundTrip() {
        Order toSave = newOrder("ord-1", Instant.parse("2024-01-01T10:00:00Z"), OrderStatus.CREATED);

        Order saved = repository.save(toSave);
        assertNotNull(saved);
        assertEquals("ord-1", saved.getId());

        Order found = repository.getOrder("ord-1");
        assertNotNull(found);
        assertEquals("ord-1", found.getId());
        assertEquals(OrderStatus.CREATED, found.getStatus());
    }

    @Test
    void delete_removesDocument() {
        repository.save(newOrder("ord-2", Instant.parse("2024-01-01T11:00:00Z"), OrderStatus.CREATED));
        assertNotNull(repository.getOrder("ord-2"));

        repository.delete("ord-2");
        assertNull(repository.getOrder("ord-2"));
    }

    @Test
    void findByStatusAndDateRange_returnsSortedFromDate() {
        repository.save(newOrder("a", Instant.parse("2024-01-01T09:00:00Z"), OrderStatus.CREATED));
        repository.save(newOrder("b", Instant.parse("2024-01-01T10:00:00Z"), OrderStatus.CREATED));
        repository.save(newOrder("c", Instant.parse("2024-01-01T11:00:00Z"), OrderStatus.CREATED));
        repository.save(newOrder("x", Instant.parse("2024-01-01T08:00:00Z"), OrderStatus.READY)); // different status

        var list = repository.findByStatusAndDateRange(OrderStatus.CREATED, Instant.parse("2024-01-01T09:30:00Z"));

        assertEquals(2, list.size());
        assertEquals("b", list.get(0).getId());
        assertEquals("c", list.get(1).getId());
    }

    @Test
    void findNextByStatus_returnsEarliestCreated() {
        repository.save(newOrder("n1", Instant.parse("2024-01-01T10:00:00Z"), OrderStatus.CREATED));
        repository.save(newOrder("n0", Instant.parse("2024-01-01T09:00:00Z"), OrderStatus.CREATED));

        Optional<Order> next = repository.findNextByStatus(OrderStatus.CREATED);
        assertTrue(next.isPresent());
        assertEquals("n0", next.get().getId());
    }

    @Test
    void countPrecedingOrders_countsNotReadyBeforeGivenTime() {
        repository.save(newOrder("r1", Instant.parse("2024-01-01T08:00:00Z"), OrderStatus.CREATED));
        repository.save(newOrder("r3", Instant.parse("2024-01-01T10:00:00Z"), OrderStatus.IN_PROGRESS));
        repository.save(newOrder("r4", Instant.parse("2024-01-01T11:00:00Z"), OrderStatus.READY)); // after threshold and READY should not count

        Long count = repository.countPrecedingOrders(Instant.parse("2024-01-01T10:30:00Z"));
        assertEquals(2L, count);
    }
}
