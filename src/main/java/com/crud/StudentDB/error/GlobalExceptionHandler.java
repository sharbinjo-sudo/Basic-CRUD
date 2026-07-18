package com.crud.StudentDB.error;

import com.crud.StudentDB.ft.ApiError;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler 
{
    @ExceptionHandler(StudentNotFound.class)
    public ResponseEntity<ApiError> handleStudentNotFound(StudentNotFound exception) 
    {
        return buildResponse(HttpStatus.NOT_FOUND,exception.getMessage(),Map.of());
    }
    @ExceptionHandler(DuplicateEmail.class)
    public ResponseEntity<ApiError> handleDuplicateEmail(DuplicateEmail exception) 
    {
        return buildResponse(HttpStatus.CONFLICT,exception.getMessage( ),Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) 
    {
        Map<String, String> fieldErrors =new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(fieldError ->fieldErrors.putIfAbsent(fieldError.getField(),fieldError.getDefaultMessage()));
        return buildResponse(HttpStatus.BAD_REQUEST,"Validation failed",fieldErrors);
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException exception)
     {
        return buildResponse(HttpStatus.BAD_REQUEST,exception.getMessage(),Map.of( ));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJson(HttpMessageNotReadableException exception) 
    {
        return buildResponse(HttpStatus.BAD_REQUEST,"Invalid JSON or date format. Use yyyy-MM-dd for DOB.",Map.of());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDatabaseConstraint(DataIntegrityViolationException exception) 
    {
        return buildResponse(HttpStatus.CONFLICT,"A database constraint was violated",Map.of());
    }
    private ResponseEntity<ApiError> buildResponse(HttpStatus status,String message,Map<String, String> fieldErrors) 
    {
        ApiError error = new ApiError(Instant.now(),status.value(),status.getReasonPhrase(),message,fieldErrors);
        return ResponseEntity.status(status).body(error);
}
}