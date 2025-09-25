package it.gisella.infrastructure.mongo.dto;

import it.gisella.domain.model.Customer;
import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.model.Product;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Slf4j
@Setter
@Getter
@Data
@Builder(setterPrefix = "with")
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class MongoOrder {
    @Id
    private String id;
    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
    private Customer customer;
    private List<Product> products;
    private Double total;
    private OrderStatus status;
    private String note;

    public static MongoOrder fromOrder(Order order) {
        return MongoOrder.builder()
                .withId(order.getId() != null ? order.getId().toString() : null)
                .withCreatedAt(order.getCreatedAt())
                .withUpdatedAt(Instant.now())
                .withCustomer(order.getCustomer())
                .withProducts(order.getProducts())
                .withStatus(order.getStatus())
                .withNote(order.getNote())
                .build();
    }

    public Order toOrder() {
        String orderId = null;
        if (this.getId() != null) {
            try {
                orderId = this.getId();
            } catch (NumberFormatException ignored) {
                log.warn("Invalid order id: {}", this.getId());
            }
        }
        return Order.builder()
                .withId(orderId)
                .withCreatedAt(this.getCreatedAt())
                .withCustomer(this.getCustomer())
                .withProducts(this.getProducts())
                .withStatus(this.getStatus())
                .withNote(this.getNote())
                .build();
    }
}
