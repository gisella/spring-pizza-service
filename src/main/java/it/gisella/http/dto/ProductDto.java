package it.gisella.http.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder(setterPrefix = "with")
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "ProductDto", description = "Dettaglio di un prodotto nell'ordine")
public class ProductDto {
    @Schema(description = "ID del prodotto", example = "PZ-001", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
            @NotBlank
    String productId;

    @Schema(description = "Quantità richiesta per il prodotto", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    @Min(1)
    @Max(10)
    Integer quantity;

    @Schema(description = "Lista di ingredienti da escludere", example = "[\"mozzarella\", \"acciughe\"]")
    List<String> excludedIngredients;
}