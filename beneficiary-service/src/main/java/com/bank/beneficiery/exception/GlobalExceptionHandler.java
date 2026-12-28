package com.bank.beneficiery.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BeneficiaryNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            BeneficiaryNotFoundException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "BENEFICIARY_NOT_FOUND",
                "Beneficiary not found",
                request);
    }

    @ExceptionHandler(DuplicateBeneficiaryException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(
            DuplicateBeneficiaryException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "DUPLICATE_BENEFICIARY",
                ex.getMessage(),
                request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": "
                        + error.getDefaultMessage())
                .findFirst()
                .orElse("Invalid request");

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                message,
                request);
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String code,
            String message,
            WebRequest request) {

        Map<String, Object> error = new LinkedHashMap<>();

        error.put("timestamp", Instant.now().toString());
        error.put("status", status.value());
        error.put("code", code);
        error.put("message", message);

        String path = request instanceof ServletWebRequest servlet
                ? servlet.getRequest().getRequestURI()
                : "";

        error.put("path", path);

        return ResponseEntity.status(status).body(error);
    }
}