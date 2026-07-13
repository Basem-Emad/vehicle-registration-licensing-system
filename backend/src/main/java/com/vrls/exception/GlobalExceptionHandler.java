package com.vrls.exception;

import com.vrls.dto.response.ApiResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 1. Handling Custom ResourceNotFoundException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleResourceNotFound(ResourceNotFoundException ex) {

        log.error("Resource not found exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    // 2. Handling Custom BadRequestException
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleBadRequest(BadRequestException ex) {

        log.error("Bad request exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 3. Handling Custom InvalidCredentialsException (401 Unauthorized)
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleInvalidCredentials(InvalidCredentialsException ex) {

        log.error("Invalid credentials exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    // 4. Handling Custom UnauthorizedException (403 Forbidden)
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleUnauthorized(UnauthorizedException ex) {

        log.error("Unauthorized/Forbidden exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    // 5. Handling Custom DuplicateResourceException (409 Conflict)
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleDuplicateResource(DuplicateResourceException ex) {

        log.error("Duplicate resource exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(response);
    }

    // 6. Handling Validation Errors (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        ));

        log.error("Validation failed: {}", errors);

        ApiResponseDTO<Map<String, String>> response =
                ApiResponseDTO.error(
                        "Validation failed",
                        errors
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 7. Handling Malformed JSON / Invalid HTTP Message Body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex) {

        log.error("Malformed JSON request: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        "Malformed JSON request body or invalid data types",
                        null
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 8. Handling Access / Denied Exceptions
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleAccessDenied(
            AccessDeniedException ex) {

        log.error("Access denied: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        "Access denied",
                        null
                );

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    // 9. Handling Global/Generic Exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleGlobalException(Exception ex) {

        log.error("Internal Server Error", ex);

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        "Internal server error",
                        null
                );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    // 10. Handling Constraint violation Exceptions
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponseDTO<Map<String, String>>> handleConstraintViolation(
            ConstraintViolationException ex) {

        Map<String, String> errors = new HashMap<>();

        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {

            errors.put(
                    violation.getPropertyPath().toString(),
                    violation.getMessage()
            );
        }

        log.error("Constraint violations: {}", errors);

        ApiResponseDTO<Map<String, String>> response =
                ApiResponseDTO.error(
                        "Validation failed",
                        errors
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 11. Handling Illegal Operation Exceptions
    @ExceptionHandler(IllegalOperationException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleIllegalOperation(
            IllegalOperationException ex) {

        log.error("Illegal operation: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 12. Handling ValidationException
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleValidationException(
            ValidationException ex) {

        log.error("Validation exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 13. Handling PaymentException
    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handlePaymentException(
            PaymentException ex) {

        log.error("Payment exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 14. Handling AlreadyExistsException
    @ExceptionHandler(AlreadyExistsException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleAlreadyExistsException(
            AlreadyExistsException ex) {

        log.error("Already exists exception: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(response);
    }

    // 15. Handling Data Integrity Violation Exceptions
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {

        log.error("Data integrity violation: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        "Database constraint violation",
                        null
                );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(response);
    }

    // 16. Handling Missing Request Parameter Exceptions
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleMissingRequestParameter(
            MissingServletRequestParameterException ex) {

        log.error("Missing request parameter: {}", ex.getParameterName());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getParameterName() + " is required",
                        null
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 17. Handling Illegal Argument Exceptions
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleIllegalArgument(
            IllegalArgumentException ex) {

        log.error("Illegal argument: {}", ex.getMessage());

        ApiResponseDTO<Void> response =
                ApiResponseDTO.error(
                        ex.getMessage(),
                        null
                );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }


}