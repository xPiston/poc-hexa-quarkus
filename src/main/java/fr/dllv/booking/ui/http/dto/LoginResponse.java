package fr.dllv.booking.ui.http.dto;

public record LoginResponse(String token, UserDto user) {
}
