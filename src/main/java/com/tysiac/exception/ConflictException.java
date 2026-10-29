package com.tysiac.exception;

//Zasób już istnieje np. zajęty nick, HTTP 409.
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
