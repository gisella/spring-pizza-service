package it.gisella.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class DeleteForbiddenException extends RuntimeException {
    public DeleteForbiddenException(String orderId) {
        super("Ordine con ID " + orderId + " non trovato");
    }
}
