package com.vbforge.playersapi.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistException.class)
    public ResponseEntity<ErrorDetails> handleEmailAlreadyExist(EmailAlreadyExistException ex, WebRequest req) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), req, "PLAYER_EMAIL_ALREADY_EXIST", null);
    }

    @ExceptionHandler(ClubAlreadyExistException.class)
    public ResponseEntity<ErrorDetails> handleClubAlreadyExist(ClubAlreadyExistException ex, WebRequest req) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), req, "CLUB_TITLE_ALREADY_EXIST", null);
    }

    @ExceptionHandler(ClubDoesNotExistException.class)
    public ResponseEntity<ErrorDetails> handleClubDoesNotExist(ClubDoesNotExistException ex, WebRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, "CLUB_DOES_NOT_EXIST", null);
    }

    @ExceptionHandler(PlayerNotExistException.class)
    public ResponseEntity<ErrorDetails> handlePlayerNotExist(PlayerNotExistException ex, WebRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, "PLAYER_DOES_NOT_EXIST", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> handleValidation(MethodArgumentNotValidException ex, WebRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "Validation failed", req, "VALIDATION_FAILED", errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            InvalidRequestException.class})
    public ResponseEntity<ErrorDetails> handleBadRequest(Exception ex, WebRequest req) {
        String msg = ex instanceof InvalidRequestException ? ex.getMessage()
                : "Malformed request: invalid JSON, enum value or parameter type";
        return build(HttpStatus.BAD_REQUEST, msg, req, "BAD_REQUEST", null);
    }

    /** Safety net for races on unique columns (title / email) and other constraint violations. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDetails> handleIntegrity(DataIntegrityViolationException ex, WebRequest req) {
        return build(HttpStatus.CONFLICT, "Data integrity violation (duplicate or missing reference)",
                req, "DATA_INTEGRITY_VIOLATION", null);
    }

    private ResponseEntity<ErrorDetails> build(HttpStatus status, String message, WebRequest req,
                                               String code, Map<String, String> fieldErrors) {
        ErrorDetails body = new ErrorDetails(LocalDateTime.now(), message,
                req.getDescription(false), code, fieldErrors);
        return new ResponseEntity<>(body, status);
    }
}
