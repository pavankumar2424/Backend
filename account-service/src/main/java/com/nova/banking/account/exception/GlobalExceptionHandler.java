package com.nova.banking.account.exception;
import org.springframework.web.bind.annotation.*;import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.http.*;import org.springframework.dao.DataIntegrityViolationException;import org.springframework.orm.ObjectOptimisticLockingFailureException;import java.time.*;import java.util.*;
@RestControllerAdvice public class GlobalExceptionHandler {
public record ErrorBody(Instant timestamp,int status,String code,String message,Map<String,String> fields){}
private ResponseEntity<ErrorBody> err(HttpStatus s,String code,String msg,Map<String,String> fields){return ResponseEntity.status(s).body(new ErrorBody(Instant.now(),s.value(),code,msg,fields));}
@ExceptionHandler(ApiException.class) ResponseEntity<ErrorBody> api(ApiException e){return err(e.status,e.code,e.getMessage(),Map.of());}
@ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorBody> invalid(MethodArgumentNotValidException e){Map<String,String> f=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(x->f.put(x.getField(),x.getDefaultMessage()));return err(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Validation failed",f);}
@ExceptionHandler({DataIntegrityViolationException.class,ObjectOptimisticLockingFailureException.class}) ResponseEntity<ErrorBody> conflict(Exception e){return err(HttpStatus.CONFLICT,"CONFLICT","Conflicting or concurrent update",Map.of());}
@ExceptionHandler(Exception.class) ResponseEntity<ErrorBody> other(Exception e){return err(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_ERROR","Unexpected server error",Map.of());}
}
