package it.gisella.domain.services;

import it.gisella.domain.exception.DeleteForbiddenException;
import it.gisella.domain.exception.OrderNotFoundException;
import it.gisella.domain.model.Order;
import it.gisella.domain.repository.OrderStorageInterface;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderService {
    private final OrderStorageInterface orderRepository;

    //private final ApplicationEventPublisher applicationEventPublisher;
    public OrderService(@Qualifier("mongoStandard")OrderStorageInterface orderRepository,
                        ApplicationEventPublisher applicationEventPublisher) {
        this.orderRepository = orderRepository;
        //this.applicationEventPublisher=applicationEventPublisher;
    }

    public Order createOrder(Order order) {
        log.info("Creating order {}", order);
        Order createdOrder = orderRepository.save(order);
        log.info("Order created {}", order);/*
        try {
            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }*/
        return createdOrder;
    }

    public Order getOrder(String orderId, boolean showQueue) {
        Order order = getOrder(orderId);
        if (showQueue) {
            Long count = orderRepository.countPrecedingOrders(order.getCreatedAt());
            order.setQueueLenght(count);
        }
        return order;
    }

    public Order getOrder(String orderId) {
        log.info("Getting order {}", orderId);
        Order order = orderRepository.getOrder(orderId);
        if (order == null) {
            log.warn("Order not found {}", orderId);
            //throw new NotFoundException("Order not found");
        }
        return order;
    }

    public void deleteOrder(String orderId) {
        log.info("Deleting order {}", orderId);
        var existing = orderRepository.getOrder(orderId);
        if (existing == null) {
            log.warn("Order not found {}", orderId);
            throw new OrderNotFoundException("Order not found "+orderId);
        }
        if (existing.isOpen()) {
            orderRepository.delete(orderId);
            log.info("Order deleted {}", orderId);
        } else {
            log.warn("Cannot delete order {} because it is closed or in progress", orderId);
            throw new DeleteForbiddenException("Cannot delete order " + orderId + " because it is closed or in progress");
        }

    }

    public Page<Order> listOrder(String customerName, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return orderRepository.getList(customerName, pageable);
    }
}

