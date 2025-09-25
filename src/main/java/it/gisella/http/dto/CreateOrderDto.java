package it.gisella.http.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import it.gisella.domain.model.Customer;
import it.gisella.domain.model.Order;
import it.gisella.domain.model.OrderStatus;
import it.gisella.domain.model.Product;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Data
@Getter
@Setter
@Schema(name = "CreateOrderDto", description = "Payload per creare un nuovo ordine")
public class CreateOrderDto {

    @Schema(description = "Lista dei prodotti richiesti", requiredMode = RequiredMode.REQUIRED)
    @NotNull(message = "La lista dei prodotti è obbligatoria")
    @Size(min = 1, message = "Almeno un prodotto è richiesto")
    @Valid
    List<ProductDto> products;

    @Schema(description = "Nome del cliente", example = "Mario", requiredMode = RequiredMode.REQUIRED)
    @NotEmpty
            @NotBlank
    String firstName;

    @Schema(description = "Cognome del cliente", example = "Rossi")
    String lastName;

    @Schema(description = "Telefono del cliente", example = "+39 333 1234567")
    @Pattern(regexp = "^((00|\\+)39[.\\ ]*)?3\\d{2}[.\\ ]*\\d{6,7}$", message = "Numero di telefono non valido")
            @NotEmpty
            @NotBlank
    String phone;

    public Order toOrder() {
        String fullName = (lastName != null && !lastName.isBlank()) ? firstName + " " + lastName : firstName;
        Customer customer = Customer.builder()
                .name(fullName)
                .phone(phone)
                .build();

        return Order.builder()
                .withCreatedAt(Instant.now())
                .withCustomer(customer)
                .withProducts(products.stream().map(dto-> Product.builder()
                        .withId(dto.getProductId())
                        .withQuantity(dto.getQuantity())
                        .withExcludedIngredients(dto.getExcludedIngredients())
                        .build()).toList())
                .withStatus(OrderStatus.CREATED)
                .build();
    }
}
