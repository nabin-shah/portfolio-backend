package com.nabin.portfolio.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Centralized exception handler for the entire portfolio API.
 *
 * Architecture notes:
 * - Uses @RestControllerAdvice to intercept exceptions thrown by any
 *   controller before they reach the client, as required by PROJECT_SPEC.md.
 * - Returns standardized JSON error responses so the React frontend
 *   can parse and display validation errors consistently.
 * - Currently handles MethodArgumentNotValidException (Bean Validation
 *   failures from @Valid). Additional handlers can be added here as
 *   the API grows (e.g. ResourceNotFoundException, DataIntegrityViolation).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles validation errors triggered by @Valid on controller parameters.
     *
     * Produces a JSON response like:
     * <pre>
     * {
     *   "status": 400,
     *   "error": "Validation Failed",
     *   "timestamp": "2026-07-11T02:25:00",
     *   "errors": {
     *     "senderName": "Sender name is required",
     *     "senderEmail": "Sender email must be a valid email address"
     *   }
     * }
     * </pre>
     *
     * @param ex the MethodArgumentNotValidException thrown by Spring
     * @return HTTP 400 with a map of field names → error messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        // Collect each field error into a fieldName → message map
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage())
        );

        // Build a standardized error response envelope
        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("errors", fieldErrors);

        return ResponseEntity.badRequest().body(response);
    }
}
