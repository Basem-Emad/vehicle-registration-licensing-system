package com.vrls.exception;

import com.vrls.dto.response.ApiResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import jakarta.validation.ConstraintViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 1. Handling Custom ResourceNotFoundException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        log.error("Resource not found exception: {}", ex.getMessage());
        ApiResponseDTO<Void> response = ApiResponseDTO.error(ex.getMessage(), null);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    // 2. Handling Custom BadRequestException
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleBadRequest(BadRequestException ex) {
        log.error("Bad request exception: {}", ex.getMessage());
        ApiResponseDTO<Void> response = ApiResponseDTO.error(ex.getMessage(), null);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // 3. Handling Custom InvalidCredentialsException (401 Unauthorized)
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleInvalidCredentials(InvalidCredentialsException ex) {
        log.error("Invalid credentials exception: {}", ex.getMessage());
        ApiResponseDTO<Void> response = ApiResponseDTO.error(ex.getMessage(), null);
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    // 4. Handling Custom UnauthorizedException (403 Forbidden)
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleUnauthorized(UnauthorizedException ex) {
        log.error("Unauthorized/Forbidden exception: {}", ex.getMessage());
        ApiResponseDTO<Void> response = ApiResponseDTO.error(ex.getMessage(), null);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    // 5. Handling Custom DuplicateResourceException (409 Conflict)
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleDuplicateResource(DuplicateResourceException ex) {
        log.error("Duplicate resource exception: {}", ex.getMessage());
        ApiResponseDTO<Void> response = ApiResponseDTO.error(ex.getMessage(), null);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    // 6. Handling Validation Errors (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.error("Validation failed: {}", errors);
        ApiResponseDTO<Map<String, String>> response = ApiResponseDTO.error("Validation failed", errors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // 7. Handling Malformed JSON / Invalid HTTP Message Body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.error("Malformed JSON request: {}", ex.getMessage());
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Malformed JSON request body or invalid data types", null);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // 8. Handling Access / Denied Exceptions
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleAccessDenied(AccessDeniedException ex) {

        log.error("Access denied: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        "Access denied",
                        null);

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    // 9. Handling Global/Generic Exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleGlobalException(Exception ex) {
        log.error("Internal Server Error: ", ex);

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        "Internal server error",
                        null);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    // 10. Handling Constraint violation Exceptions
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleConstraintViolation(
            ConstraintViolationException ex) {

        log.error("Constraint violation: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
}