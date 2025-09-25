package it.gisella.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Setter
@Getter
@Builder(setterPrefix = "with")
public class Order {

    private String id;
    private Instant createdAt;
    private Instant updatedAt;
    private Customer customer;
    private List<Product> products;
    private Double total;
    private OrderStatus status;
    private String note;

    private Long queueLenght;


    public boolean isOpen() {
        return getStatus().equals(OrderStatus.CREATED);
    }
}
