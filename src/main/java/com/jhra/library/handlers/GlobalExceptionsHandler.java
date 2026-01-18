package com.jhra.library.handlers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.jhra.library.exceptions.BusinessRuleViolationException;
import com.jhra.library.exceptions.OwnershipViolationException;
import com.jhra.library.exceptions.ResourceAlreadyExistsException;
import com.jhra.library.exceptions.ResourceNotFoundException;

@ControllerAdvice
public class GlobalExceptionsHandler {
  
  @ExceptionHandler(BusinessRuleViolationException.class)
  public ResponseEntity<Map<String,String> > handleBusinessRuleViolationException(BusinessRuleViolationException ex) {
    return ResponseEntity
        .badRequest()
        .body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(OwnershipViolationException.class)
  public ResponseEntity<Map<String,String> > handleOwnershipViolationException(OwnershipViolationException ex) {
    return ResponseEntity
        .status(403)
        .body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(ResourceAlreadyExistsException.class)
  public ResponseEntity<Map<String,String> > handleResourceAlreadyExistsException(ResourceAlreadyExistsException ex) {
    return ResponseEntity
        .status(409)
        .body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Map<String,String> > handleResourceNotFoundException(ResourceNotFoundException ex) {
    return ResponseEntity
        .status(404)
        .body(Map.of("error", ex.getMessage()));
  }

}
