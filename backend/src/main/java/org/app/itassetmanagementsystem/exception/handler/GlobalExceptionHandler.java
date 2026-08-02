package org.app.itassetmanagementsystem.exception.handler;

import jakarta.servlet.http.HttpServletRequest;
import org.app.itassetmanagementsystem.exception.*;
import org.app.itassetmanagementsystem.exception.response.ApiErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ==========================================================
    // Resource Not Found Exceptions (404)
    // ==========================================================

    @ExceptionHandler({
            EmployeeNotFoundException.class,
            AssetNotFoundException.class,
            RequestNotFoundException.class,
            AssetAssignmentNotFoundException.class,
            ActiveAssignmentNotFoundException.class
    })
    public ResponseEntity<ApiErrorResponse> handleResourceNotFoundException(
            RuntimeException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI());
    }

    // ==========================================================
    // Conflict Exceptions (409)
    // ==========================================================

    @ExceptionHandler({
            DuplicateResourceException.class,
            AssetUnavailableException.class,
            DataIntegrityViolationException.class
    })
    public ResponseEntity<ApiErrorResponse> handleConflictExceptions(
            Exception ex,
            HttpServletRequest request) {

        String message;

        if (ex instanceof DataIntegrityViolationException) {
            message = "The requested operation violates a database constraint.";
        } else {
            message = ex.getMessage();
        }

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                message,
                request.getRequestURI());
    }

    // ==========================================================
    // Business Rule Exceptions (400)
    // ==========================================================

    @ExceptionHandler({
            InvalidRequestStateException.class,
            EmployeeOperationNotAllowedException.class
    })
    public ResponseEntity<ApiErrorResponse> handleBusinessRuleExceptions(
            RuntimeException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request.getRequestURI());
    }

    // ==========================================================
    // Authorization Exceptions (403)
    // ==========================================================

    @ExceptionHandler({
            UnauthorizedManagerException.class,
            RequestOwnershipException.class
    })
    public ResponseEntity<ApiErrorResponse> handleAuthorizationExceptions(
            RuntimeException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.FORBIDDEN,
                ex.getMessage(),
                request.getRequestURI());
    }

    // ==========================================================
    // Validation Exceptions (400)
    // ==========================================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> validationErrors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        validationErrors.put(
                                error.getField(),
                                error.getDefaultMessage()));

        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.name())
                .message("Validation Failed")
                .path(request.getRequestURI())
                .errors(validationErrors)
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    // ==========================================================
    // Invalid JSON / Enum
    // ==========================================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request body or enum value.",
                request.getRequestURI());
    }

    // ==========================================================
    // HTTP Method Exceptions (405)
    // ==========================================================

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                ex.getMessage(),
                request.getRequestURI());
    }

    // ==========================================================
    // Authentication Exceptions (401)
    // ==========================================================

    @ExceptionHandler({
            BadCredentialsException.class,
            AuthenticationException.class
    })
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(
            Exception ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password.",
                request.getRequestURI());
    }

    // ==========================================================
    // Generic Exceptions (500)
    // ==========================================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.",
                request.getRequestURI());
    }

    // ==========================================================
    // Helper Method
    // ==========================================================

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            String path) {

        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.name())
                .message(message)
                .path(path)
                .errors(Collections.emptyMap())
                .build();

        return ResponseEntity.status(status).body(response);
    }
}