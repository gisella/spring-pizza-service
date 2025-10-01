package it.gisella.http;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.gisella.domain.exception.OrderNotFoundException;
import it.gisella.domain.model.Order;
import it.gisella.domain.services.OrderService;
import it.gisella.http.dto.CreateOrderDto;
import it.gisella.http.dto.OrderResponseDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Orders API")
@RequestMapping("/api/v1")
@Validated
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping(value = "/order", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(code = HttpStatus.CREATED)
    @Operation(summary = "Crea un nuovo ordine", description = "Crea un ordine con i prodotti richiesti e i dati del cliente")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Corpo della richiesta per creare un ordine",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = CreateOrderDto.class),
                    examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                            name = "Esempio ordine",
                            value = "{\n  \"products\": [\n    {\n      \"productId\": \"PZ-001\",\n      \"quantity\": 2,\n      \"excludedIngredients\": [\"acciughe\"]\n    }\n  ],\n  \"firstName\": \"Mario\",\n  \"lastName\": \"Rossi\",\n  \"phone\": \"+39 333 1234567\"\n}"
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ordine creato con successo"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida")
    })
    public OrderResponseDto createOrder(@Valid @org.springframework.web.bind.annotation.RequestBody CreateOrderDto orderDto) {
        Order order= orderService.createOrder(orderDto.toOrder());
        return OrderResponseDto.fromOrder(order);
    }

    @GetMapping("/order/{orderId}")
    @ResponseStatus(code = HttpStatus.OK)
    @Operation(summary = "Recupera un ordine", description = "Recupera i dettagli di un ordine esistente per ID")
    @Parameters({
            @Parameter(name = "orderId",
                    in = ParameterIn.PATH,
                    schema = @Schema(type = "string"),
                    description = "Id della ordine  sulla quale si vuole effettuare la cancellazione",
                    required = true,
                    example = "1b255fbc-140f-4286-a6db-3197f50dad23"),
            @Parameter(
                    name = "showQueue",
                    in = ParameterIn.QUERY,
                    description = "Restituisce il numero di utenti da attendere prima del turno",
                    required = false,
                    example = "true",
                    schema = @Schema(type = "boolean", defaultValue = "false")
            )

    })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ordine trovato", content = @Content(schema = @Schema(implementation = OrderResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Ordine non trovato")
    })
    public OrderResponseDto getOrder(
            @Parameter(description = "ID dell'ordine", required = true)
            @PathVariable("orderId") String orderId,
            @RequestParam(required=false, defaultValue = "false")boolean showQueue
            ) {
        Order  order= orderService.getOrder(orderId,showQueue);
        if (order == null) {
            throw new OrderNotFoundException(orderId);
        }
        return OrderResponseDto.fromOrder(order);
    }

    @DeleteMapping("/order/{orderId}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un ordine", description = "Elimina un ordine esistente per ID")
    @Parameter(name = "orderId",
            in = ParameterIn.PATH,
            schema = @Schema(type = "string"),
            description = "Id della ordine  sulla quale si vuole effettuare la cancellazione",
            required = true,
            example = "1b255fbc-140f-4286-a6db-3197f50dad23")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ordine eliminato (o già assente)"),
            @ApiResponse(responseCode = "404", description = "Ordine non trovato", content = @Content)
    })
    public ResponseEntity<Void> deleteOrder(
            @Parameter(description = "ID dell'ordine", required = true)
            @PathVariable("orderId") String orderId) {
       orderService.deleteOrder(orderId);
        return ResponseEntity.noContent().build(); // 204
    }

    @GetMapping("/orders")
    @ResponseStatus(code = HttpStatus.OK)
    @Operation(summary = "Recupera lista oridni di un utentee", description = "")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ordini trovati", content = @Content(schema = @Schema(implementation = OrderResponseDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Page<Order> getOrders(
        @RequestParam @NotNull String customerName,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        return orderService.listOrder(customerName,page,size);
    }

}
