package fr.dllv.booking.ui.http.dto;

public record CancellationResultDto(String id, String status, boolean penaltyApplied, String promotedBookingId) {
}
