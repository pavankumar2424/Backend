package bank.kyc.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import bank.kyc.support.Support;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Support.Failure.class)
    public ResponseEntity<Map<String, Object>> handleFailure(
            Support.Failure ex) {

        Map<String, Object> error = new LinkedHashMap<>();

        error.put("timestamp", Instant.now().toString());
        error.put("status", ex.status);
        error.put("code", ex.code);
        error.put("message", ex.getMessage());

        return ResponseEntity.status(ex.status).body(error);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDatabaseError(
            DataIntegrityViolationException ex) {

        Map<String, Object> error = new LinkedHashMap<>();

        error.put("timestamp", Instant.now().toString());

        // Recognize the specific unique constraint
        String constraintName =
                "kyc_applications.active_customer_id";

        boolean duplicateKyc = false;

        Throwable cause = ex;

        while (cause != null) {

            if (cause.getMessage() != null
                    && cause.getMessage().contains(constraintName)) {

                duplicateKyc = true;
                break;
            }

            cause = cause.getCause();
        }

        if (duplicateKyc) {

            error.put("status", 409);
            error.put("code", "KYC_ALREADY_EXISTS");
            error.put("message",
                    "An active KYC application already exists");

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error);
        }

        error.put("status", 500);
        error.put("code", "DATABASE_ERROR");
        error.put("message", "Unable to process request");

        return ResponseEntity.status(
                HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}