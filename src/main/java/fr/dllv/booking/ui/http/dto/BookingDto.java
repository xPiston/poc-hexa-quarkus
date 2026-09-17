package fr.dllv.booking.ui.http.dto;

import java.time.OffsetDateTime;

public record BookingDto(
        String id,
        String resourceId,
        String attendeeId,
        String status,
        boolean waitlisted,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        OffsetDateTime requestedAt) {
}
