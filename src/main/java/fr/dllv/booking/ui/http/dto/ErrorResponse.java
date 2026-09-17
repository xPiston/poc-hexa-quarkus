package fr.dllv.booking.ui.http.dto;

import java.util.Map;

public record ErrorResponse(String error, String message, Map<String, String> violations) {

    public ErrorResponse(String error, String message) {
        this(error, message, null);
    }

    public static ErrorResponse validation(Map<String, String> violations) {
        return new ErrorResponse("ValidationError", "Les donnees envoyees sont invalides.", violations);
    }
}
