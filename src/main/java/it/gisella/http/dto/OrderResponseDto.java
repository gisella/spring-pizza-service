package it.gisella.http.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Builder(setterPrefix = "with")
@Setter
@Getter
public class OrderResponseDto {
    @Schema(name = "Products list", example = "1", required = true)
    List<ProductDto> products;
    @Schema(name = "order ID", example = "1", required = true)
    String orderId;
    @Schema(name = "status", example = "1", required = true)
    OrderStatus status;
    @Schema(name = "created at", example = "1", required = true)
    String createdAt;
    @Schema(name = "Updated at", example = "1")
    String updatedAt;
    @Schema(name = "queueLenght", example = "4", description = "Numero di ordini da servire prima di questo")
    Long queueLenght;
    public static OrderResponseDto fromOrder(Order order){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
                .withZone(ZoneId.of("Europe/Rome"));


        return OrderResponseDto.builder()
                .withOrderId(order.getId().toString())
                .withStatus(order.getStatus())
                .withProducts(order.getProducts().stream().map(product -> ProductDto.builder()
                        .withQuantity(product.getQuantity())
                        .withProductId(product.getId())
                        .build()).toList())
                .withUpdatedAt(Optional.ofNullable(order.getUpdatedAt())
                        .map(formatter::format)
                        .orElse(null))
                .withCreatedAt(formatter.format(order.getCreatedAt()))
                .withQueueLenght(order.getQueueLenght())
                .build();
    }
}
