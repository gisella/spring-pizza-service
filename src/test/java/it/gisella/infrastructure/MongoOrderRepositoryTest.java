package it.gisella.infrastructure;

import it.gisella.domain.model.Customer;
import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.model.Product;
import it.gisella.infrastructure.mongo.dto.MongoOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MongoOrderRepositoryTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private MongoOrderRepository repository;

    private Order sampleOrder;

    @BeforeEach
    void setup() {
        sampleOrder = Order.builder()
                .withId("abc")
                .withCreatedAt(Instant.parse("2024-01-01T10:15:30Z"))
                .withCustomer(Customer.builder().name("Mario").phone("123").build())
                .withProducts(List.of(Product.builder().withId("p1").withName("Margherita").withPrice(5.0).withQuantity(1).build()))
                .withStatus(OrderStatus.CREATED)
                .withNote("extra mozzarella")
                .build();
    }

    @Test
    void save_persistsAndReturnsMappedOrder() {
        MongoOrder savedMongo = MongoOrder.fromOrder(sampleOrder);
        when(mongoTemplate.save(any(MongoOrder.class), eq("orders"))).thenReturn(savedMongo);

        Order result = repository.save(sampleOrder);

        assertNotNull(result);
        assertEquals(sampleOrder.getId(), result.getId());
        verify(mongoTemplate).save(any(MongoOrder.class), eq("orders"));
    }

    @Test
    void save_throwsOnNull() {
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void delete_removesById() {
        repository.delete("abc");
        verify(mongoTemplate).remove(any(Query.class), eq(MongoOrder.class));
    }

    @Test
    void delete_throwsOnBlankId() {
        assertThrows(IllegalArgumentException.class, () -> repository.delete(" "));
        assertThrows(IllegalArgumentException.class, () -> repository.delete(null));
        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void getOrder_returnsNullOnBlankOrMissing() {
        assertNull(repository.getOrder(""));
        assertNull(repository.getOrder(" "));

        when(mongoTemplate.findById("abc", MongoOrder.class)).thenReturn(null);
        assertNull(repository.getOrder("abc"));
        verify(mongoTemplate).findById("abc", MongoOrder.class);
    }

    @Test
    void getOrder_mapsWhenFound() {
        MongoOrder mo = MongoOrder.fromOrder(sampleOrder);
        when(mongoTemplate.findById("abc", MongoOrder.class)).thenReturn(mo);

        Order found = repository.getOrder("abc");
        assertNotNull(found);
        assertEquals("abc", found.getId());
        verify(mongoTemplate).findById("abc", MongoOrder.class);
    }

    @Test
    void findByStatusAndDateRange_returnsMappedList() {
        MongoOrder m1 = MongoOrder.fromOrder(sampleOrder);
        when(mongoTemplate.find(any(Query.class), eq(MongoOrder.class))).thenReturn(List.of(m1));

        List<Order> orders = repository.findByStatusAndDateRange(OrderStatus.CREATED, Instant.parse("2023-12-31T00:00:00Z"));

        assertEquals(1, orders.size());
        assertEquals("abc", orders.get(0).getId());
        verify(mongoTemplate).find(any(Query.class), eq(MongoOrder.class));
    }

    @Test
    void findNextByStatus_returnsOptionalMapped() {
        MongoOrder m1 = MongoOrder.fromOrder(sampleOrder);
        when(mongoTemplate.findOne(any(Query.class), eq(MongoOrder.class))).thenReturn(m1);

        Optional<Order> opt = repository.findNextByStatus(OrderStatus.CREATED);
        assertTrue(opt.isPresent());
        assertEquals("abc", opt.get().getId());
        verify(mongoTemplate).findOne(any(Query.class), eq(MongoOrder.class));
    }

    @Test
    void findNextByStatus_returnsEmptyWhenNone() {
        when(mongoTemplate.findOne(any(Query.class), eq(MongoOrder.class))).thenReturn(null);
        Optional<Order> opt = repository.findNextByStatus(OrderStatus.READY);
        assertTrue(opt.isEmpty());
    }

    @Test
    void countPrecedingOrders_delegatesToMongoTemplate() {
        when(mongoTemplate.count(any(Query.class), eq(MongoOrder.class))).thenReturn(42L);
        Long count = repository.countPrecedingOrders(Instant.parse("2024-01-01T10:00:00Z"));
        assertEquals(42L, count);
        verify(mongoTemplate).count(any(Query.class), eq(MongoOrder.class));
    }
}
