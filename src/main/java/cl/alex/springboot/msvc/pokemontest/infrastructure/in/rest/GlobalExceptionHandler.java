package cl.alex.springboot.msvc.pokemontest.infrastructure.in.rest;

import cl.alex.springboot.msvc.pokemontest.domain.exception.PokemonNotFoundException;
import org.apache.camel.CamelExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException; // <--- IMPORTANTE

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    // not found (404)
    @ExceptionHandler(PokemonNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(PokemonNotFoundException ex, WebRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    // argumentos invalidos
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleBadRequest(IllegalArgumentException ex, WebRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid Parameters", ex.getMessage(), request);
    }

    // error tipo de dato
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String name = ex.getName();
        String type = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        Object value = ex.getValue();
        String message = String.format("El parámetro '%s' debe ser de tipo '%s'. El valor '%s' no es válido.", name, type, value);
        
        return buildResponse(HttpStatus.BAD_REQUEST, "Type Mismatch", message, request);
    }

    // errores generales (500, 502, 504)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneral(Exception ex, WebRequest request) {
        String msg = ex.getMessage();
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String errorType = "Internal Error";

        // Desempaquetar error de Camel si es necesario
        Throwable cause = ex;
        if (ex instanceof CamelExecutionException && ex.getCause() != null) {
            cause = ex.getCause();
            msg = cause.getMessage();
        }

        // valida error 404
        if (cause instanceof PokemonNotFoundException) {
            return handleNotFound((PokemonNotFoundException) cause, request);
        }

        // valida etiquetas de Camel (Timeout/API Error)
        if (msg != null) {
            if (msg.contains("TIMEOUT:")) {
                status = HttpStatus.GATEWAY_TIMEOUT; // 504
                errorType = "Gateway Timeout";
                msg = msg.replace("TIMEOUT:", "").trim();
            } else if (msg.contains("API_ERROR:")) {
                status = HttpStatus.BAD_GATEWAY; // 502
                errorType = "Bad Gateway";
                msg = msg.replace("API_ERROR:", "").trim();
            }
        }

        return buildResponse(status, errorType, msg, request);
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String error, String msg, WebRequest request) {
        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(error)
                .message(msg)
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return new ResponseEntity<>(response, status);
    }
}