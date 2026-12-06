package com.example.library.controller;

import com.example.library.dto.ErrorDto;
import com.example.library.dto.ValidationErrorDto;
import com.example.library.exception.DuplicateIsbnException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //Gestion error duplicado (ERROR 409)
    @ExceptionHandler(DuplicateIsbnException.class)
    public ResponseEntity<ErrorDto> handlerDuplicate(
            DuplicateIsbnException ex, HttpServletRequest request
    ){
        return error(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    //CUERPO DE ERROR
    private ResponseEntity<ErrorDto> error(HttpStatus status, String message, HttpServletRequest request) {
        ErrorDto body = new ErrorDto(status.value(), status.getReasonPhrase(), message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

    //ERROR DE VALIDACIONES @VALID (ERROR 400)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorDto> handleValidation(MethodArgumentNotValidException ex,
                                                               HttpServletRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fields.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ValidationErrorDto body = new ValidationErrorDto(
                400, "Bad Request", request.getRequestURI(), fields);
        return ResponseEntity.badRequest().body(body);
    }
    //Cualquier otro error (ERROR 500, ...)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {}", request.getRequestURI(), ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", request);
    }

}
