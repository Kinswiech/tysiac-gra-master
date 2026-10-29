package com.tysiac.exception;

import java.time.LocalDateTime;
import java.util.List;

//Jednolity format błędu API, frontend pokazuje pole message
public record ApiError(int status, String message, List<String> details, LocalDateTime timestamp) {

    //Błąd bez listy szczegółów, z bieżącym czasem
    public static ApiError of(int status, String message) {
        return new ApiError(status, message, List.of(), LocalDateTime.now());
    }
}
