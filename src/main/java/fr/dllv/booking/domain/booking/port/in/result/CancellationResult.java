package fr.dllv.booking.domain.booking.port.in.result;

public record CancellationResult(String bookingId, String status, boolean penaltyApplied,
        String promotedBookingId) {
}
