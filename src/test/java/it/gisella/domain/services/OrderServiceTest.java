package it.gisella.domain.services;

import it.gisella.domain.exception.DeleteForbiddenException;
import it.gisella.domain.exception.OrderNotFoundException;
import it.gisella.domain.model.Customer;
import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.model.Product;
import it.gisella.domain.repository.OrderStorageInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderStorageInterface orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order openOrder;
    private Order nonOpenOrder;

    @BeforeEach
    void setUp() {
        openOrder = Order.builder()
                .withId("id-1")
                .withCreatedAt(Instant.now())
                .withCustomer(Customer.builder().name("Mario").phone("123").build())
                .withProducts(List.of(Product.builder().withId("p1").withName("Margherita").withPrice(5.0).withQuantity(1).build()))
                .withStatus(OrderStatus.CREATED)
                .withNote("no basil")
                .build();

        nonOpenOrder = Order.builder()
                .withId("id-2")
                .withCreatedAt(Instant.now())
                .withCustomer(Customer.builder().name("Luigi").phone("456").build())
                .withProducts(List.of(Product.builder().withId("p2").withName("Marinara").withPrice(4.0).withQuantity(1).build()))
                .withStatus(OrderStatus.READY)
                .build();
    }

    @Test
    void createOrder_delegatesToRepositoryAndReturnsCreated() {
        when(orderRepository.save(any(Order.class))).thenReturn(openOrder);

        Order created = orderService.createOrder(openOrder);

        assertNotNull(created);
        assertEquals("id-1", created.getId());

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository, times(1)).save(captor.capture());
        assertEquals(openOrder, captor.getValue());
    }

    @Test
    void getOrder_returnsOrderIfPresent() {
        when(orderRepository.getOrder("id-1")).thenReturn(openOrder);

        Order result = orderService.getOrder("id-1");

        assertNotNull(result);
        assertEquals("id-1", result.getId());
        verify(orderRepository).getOrder("id-1");
    }

    @Test
    void getOrder_returnsNullIfAbsent() {
        when(orderRepository.getOrder("missing")).thenReturn(null);

        Order result = orderService.getOrder("missing");

        assertNull(result);
        verify(orderRepository).getOrder("missing");
    }

    @Test
    void deleteOrder_deletesWhenOrderIsOpen() {
        when(orderRepository.getOrder("id-1")).thenReturn(openOrder);

        orderService.deleteOrder("id-1");

        verify(orderRepository).getOrder("id-1");
        verify(orderRepository).delete("id-1");
    }

    @Test
    void deleteOrder_throwsWhenOrderIsNotOpen() {
        when(orderRepository.getOrder("id-2")).thenReturn(nonOpenOrder);

        DeleteForbiddenException ex = assertThrows(DeleteForbiddenException.class,
                () -> orderService.deleteOrder("id-2"));
        assertTrue(ex.getMessage().contains("Cannot delete order id-2"));

        verify(orderRepository).getOrder("id-2");
        verify(orderRepository, never()).delete(anyString());
    }

    @Test
    void deleteOrder_throwsWhenOrderDoesNotExist() {
        when(orderRepository.getOrder("missing")).thenReturn(null);

        OrderNotFoundException ex = assertThrows(OrderNotFoundException.class,
                () -> orderService.deleteOrder("missing"));
        assertTrue(ex.getMessage().contains("missing"));

        verify(orderRepository).getOrder("missing");
        verify(orderRepository, never()).delete(anyString());
    }
}
