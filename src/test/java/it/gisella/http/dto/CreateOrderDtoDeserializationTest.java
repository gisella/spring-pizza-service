package it.gisella.http.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class CreateOrderDtoDeserializationTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void deserializesValidPayloadAndPassesValidation() throws Exception {
        String json = """
                {
                  "products": [
                    {
                      "productId": "PZ-001",
                      "quantity": 2,
                      "excludedIngredients": ["acciughe"]
                    }
                  ],
                  "firstName": "Mario",
                  "lastName": "Rossi",
                  "phone": "+39 333 1234567"
                }
                """;

        CreateOrderDto dto = mapper.readValue(json, CreateOrderDto.class);

        assertNotNull(dto);
        assertEquals("Mario", dto.getFirstName());
        assertEquals("Rossi", dto.getLastName());
        assertEquals("+39 333 1234567", dto.getPhone());

        assertNotNull(dto.getProducts());
        assertEquals(1, dto.getProducts().size());
        ProductDto p = dto.getProducts().get(0);
        assertEquals("PZ-001", p.getProductId());
        assertEquals(2, p.getQuantity());
        assertNotNull(p.getExcludedIngredients());
        assertEquals(1, p.getExcludedIngredients().size());
        assertEquals("acciughe", p.getExcludedIngredients().get(0));

        Set<ConstraintViolation<CreateOrderDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Expected no validation violations but got:  violations");
    }

    @Test
    void failsValidationWhenFirstNameIsBlank() throws Exception {
        String json = """
                  {
                  "products": [ { "productId": "PZ-001", "quantity": 1 } ],
                  "firstName": " ",
                  "phone": "+39 333 1234567"
                }""";

        CreateOrderDto dto = mapper.readValue(json, CreateOrderDto.class);
        Set<ConstraintViolation<CreateOrderDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        boolean hasFirstNameViolation = violations.stream()
                .anyMatch(v -> "firstName".equals(v.getPropertyPath().toString()));
        assertTrue(hasFirstNameViolation, "Expected a violation on firstName");
    }
}
