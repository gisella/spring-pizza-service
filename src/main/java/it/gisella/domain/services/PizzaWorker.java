package it.gisella.domain.services;

import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.repository.OrderStorageInterface;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
@Slf4j
@Service
public class PizzaWorker {

    private final OrderStorageInterface orderRepository;

    public PizzaWorker(@Qualifier("mongoStandard") OrderStorageInterface orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Scheduled(fixedRate = 5000) // ogni 5 secondi
    public void processOrders() {
        log.info("[WORKER]: Pizzaiolo is processing orders");
        orderRepository.findNextByStatus(OrderStatus.CREATED)
                .ifPresentOrElse(order->{
                    order.setStatus(OrderStatus.IN_PROGRESS);
                    orderRepository.save(order);
                    log.info("[WORKER]: PIZZA IN PROGRESS {}", order.getId());
                    // simuliamo il tempo di preparazione
                    try { Thread.sleep(10000); } catch (InterruptedException ignored) {}
                    order.setStatus(OrderStatus.READY);
                    orderRepository.save(order);
                    log.info("[WORKER]: PIZZA READY {}", order.getId());
                }, ()-> log.info("[WORKER]: Pizzaiolo is idle"));
    }
}

