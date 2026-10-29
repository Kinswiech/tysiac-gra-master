package com.tysiac.exception;

import com.tysiac.engine.GameRuleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

//Zamienia wyjątki na jednolitą odpowiedź JSON z właściwym kodem HTTP. Dzięki temu kontrolery i
//serwisy tylko rzucają wyjątki, a frontend zawsze dostaje komunikat po polsku
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    //Ruch niezgodny z zasadami gry
    @ExceptionHandler(GameRuleException.class)
    public ResponseEntity<ApiError> handleRule(GameRuleException e) {
        return respond(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    //404 - nie ma takiego gracza / partii / modelu
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException e) {
        return respond(HttpStatus.NOT_FOUND, e.getMessage());
    }

    //409 - np. zajęty nick przy rejestracji
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(ConflictException e) {
        return respond(HttpStatus.CONFLICT, e.getMessage());
    }

    //401 - zły nick lub hasło
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException e) {
        return respond(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    //400 - niepoprawne dane
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException e) {
        return respond(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    //400 - nie przeszła walidacja @Valid; komunikat = pierwszy błąd pola, w details wszystkie
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException e) {
        List<String> details = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .findFirst().orElse("Niepoprawne dane");
        return ResponseEntity.badRequest()
                .body(new ApiError(HttpStatus.BAD_REQUEST.value(), message, details, LocalDateTime.now()));
    }

    //400 - JSON, którego nie da się odczytać
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException e) {
        return respond(HttpStatus.BAD_REQUEST, "Niepoprawny format żądania");
    }

    //Wyjątki Springa, które same niosą status HTTP (np. 404 brak zasobu, 405 zła metoda)
    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ApiError> handleSpringStatus(ErrorResponseException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body(ApiError.of(e.getStatusCode().value(), e.getBody().getDetail()));
    }

    //404 - nieznany adres
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException e) {
        return respond(HttpStatus.NOT_FOUND, "Nie znaleziono: " + e.getResourcePath());
    }

    //405 - zła metoda HTTP
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethod(HttpRequestMethodNotSupportedException e) {
        return respond(HttpStatus.METHOD_NOT_ALLOWED, e.getMessage());
    }

    //500 - nieprzewidziany błąd: logujemy szczegóły, graczowi ogólny komunikat
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception e) {
        log.error("Nieobsłużony błąd", e);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "Wystąpił błąd serwera");
    }

    private static ResponseEntity<ApiError> respond(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ApiError.of(status.value(), message));
    }
}
