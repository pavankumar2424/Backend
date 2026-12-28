package com.bank.transactions.exception;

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
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            TransactionNotFoundException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "TRANSACTION_NOT_FOUND",
                ex.getMessage(),
                request
        );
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
                request
        );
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

        String path = request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : "";

        error.put("path", path);

        return ResponseEntity.status(status).body(error);
    }
    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<Map<String, Object>> handleIdempotencyConflict(
            IdempotencyConflictException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "IDEMPOTENCY_CONFLICT",
                ex.getMessage(),
                request
        );
    }
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> handleOptimisticLocking(
            OptimisticLockingFailureException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "CONCURRENT_MODIFICATION",
                "Transaction was modified by another request. Please refresh and try again.",
                request
        );
    }
    @ExceptionHandler(LedgerPostingException.class)
    public ResponseEntity<Map<String, Object>> handleLedgerPosting(
            LedgerPostingException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "LEDGER_POSTING_CONFLICT",
                ex.getMessage(),
                request
        );
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidArgument(
            IllegalArgumentException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "INVALID_REQUEST",
                ex.getMessage(),
                request
        );
    }
    @ExceptionHandler(BeneficiaryNotEligibleException.class)
    public ResponseEntity<Map<String, Object>> handleBeneficiaryNotEligible(
            BeneficiaryNotEligibleException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "BENEFICIARY_NOT_ELIGIBLE",
                ex.getMessage(),
                request
        );
    }
    @ExceptionHandler(BeneficiaryServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleBeneficiaryUnavailable(
            BeneficiaryServiceUnavailableException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "BENEFICIARY_SERVICE_UNAVAILABLE",
                "Beneficiary verification is temporarily unavailable",
                request
        );
    }
    @ExceptionHandler(BeneficiaryNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBeneficiaryNotFound(
            BeneficiaryNotFoundException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "BENEFICIARY_NOT_FOUND",
                "Beneficiary not found",
                request
        );
    }
    @ExceptionHandler(DownstreamAuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleDownstreamAuth(
            DownstreamAuthenticationException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "DOWNSTREAM_AUTHENTICATION_FAILED",
                "Unable to authenticate with Beneficiary Service",
                request
        );
    }

    @ExceptionHandler(DownstreamAccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleDownstreamAccess(
            DownstreamAccessDeniedException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "BENEFICIARY_ACCESS_DENIED",
                "Beneficiary access denied",
                request
        );
    }
    @ExceptionHandler(BeneficiaryServiceTimeoutException.class)
    public ResponseEntity<Map<String, Object>> handleBeneficiaryTimeout(
            BeneficiaryServiceTimeoutException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.GATEWAY_TIMEOUT,
                "BENEFICIARY_SERVICE_TIMEOUT",
                "Beneficiary verification timed out",
                request
        );
    }
    
    @ExceptionHandler(KycNotApprovedException.class)
    public ResponseEntity<Map<String, Object>> handleKycNotApproved(
            KycNotApprovedException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "KYC_NOT_APPROVED",
                ex.getMessage(),
                request
        );
    }
    @ExceptionHandler(KycServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleKycUnavailable(
            KycServiceUnavailableException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "KYC_SERVICE_UNAVAILABLE",
                "KYC verification is temporarily unavailable",
                request
        );
    }
    @ExceptionHandler(KycServiceTimeoutException.class)
    public ResponseEntity<Map<String, Object>> handleKycTimeout(
            KycServiceTimeoutException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.GATEWAY_TIMEOUT,
                "KYC_SERVICE_TIMEOUT",
                "KYC verification timed out",
                request
        );
    }
    @ExceptionHandler(KycDownstreamException.class)
    public ResponseEntity<Map<String, Object>> handleKycDownstream(
            KycDownstreamException ex,
            WebRequest request) {

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "KYC_DOWNSTREAM_ERROR",
                "Unable to verify KYC eligibility",
                request
        );
    }
}