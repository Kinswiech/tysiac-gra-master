package com.tysiac.exception;

//Brak zasobu (gracz, partia, model) - HTTP 404
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
