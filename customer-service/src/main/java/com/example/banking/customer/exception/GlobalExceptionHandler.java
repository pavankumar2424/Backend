package com.example.banking.customer.exception;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.dao.DataIntegrityViolationException;import org.springframework.orm.ObjectOptimisticLockingFailureException;import org.springframework.security.access.AccessDeniedException;import java.time.Instant;import java.util.*;
@RestControllerAdvice public class GlobalExceptionHandler {
 record ErrorBody(Instant timestamp,int status,String message,Map<String,String> fieldErrors){}
 @ExceptionHandler(ApiException.class) ResponseEntity<ErrorBody> api(ApiException e){return ResponseEntity.status(e.status).body(new ErrorBody(Instant.now(),e.status.value(),e.getMessage(),Map.of()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorBody> invalid(MethodArgumentNotValidException e){Map<String,String> fields=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(f->fields.put(f.getField(),f.getDefaultMessage()));return ResponseEntity.badRequest().body(new ErrorBody(Instant.now(),400,"Validation failed",fields));}
 @ExceptionHandler({DataIntegrityViolationException.class,ObjectOptimisticLockingFailureException.class}) ResponseEntity<ErrorBody> conflict(Exception e){return ResponseEntity.status(409).body(new ErrorBody(Instant.now(),409,"Conflict or concurrent modification",Map.of()));}
 @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ErrorBody> forbidden(Exception e){return ResponseEntity.status(403).body(new ErrorBody(Instant.now(),403,"Forbidden",Map.of()));}
 @ExceptionHandler(Exception.class) ResponseEntity<ErrorBody> other(Exception e){return ResponseEntity.status(500).body(new ErrorBody(Instant.now(),500,"Internal server error",Map.of()));}
}
