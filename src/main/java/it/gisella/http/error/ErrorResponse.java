package it.gisella.http.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@Schema(name = "ErrorResponse", description = "Struttura standard per le risposte di errore")
public class ErrorResponse {

    @Schema(description = "Timestamp dell'errore in UTC", example = "2025-01-01T12:34:56.789Z")
    private Instant timestamp;

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Nome dell'errore HTTP", example = "Bad Request")
    private String error;

    @Schema(description = "Messaggio principale dell'errore", example = "Validazione fallita")
    private String message;

    @Schema(description = "Path della richiesta", example = "/order")
    private String path;

    @Schema(description = "Dettagli aggiuntivi dell'errore (es. campi non validi)")
    private List<String> details;
}
