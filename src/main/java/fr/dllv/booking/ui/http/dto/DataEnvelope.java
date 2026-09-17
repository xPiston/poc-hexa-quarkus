package fr.dllv.booking.ui.http.dto;

/**
 * Enveloppe { "data": ... }, comme les API Resources cote Symfony/Laravel.
 */
public record DataEnvelope<T>(T data) {
}
