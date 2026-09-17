package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.shared.exception.DomainException;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public final class InvalidTimeSlotException extends DomainException {

    private InvalidTimeSlotException(String message) {
        super(message);
    }

    public static InvalidTimeSlotException endBeforeStart(OffsetDateTime start, OffsetDateTime end) {
        return new InvalidTimeSlotException(
                "La fin du creneau (%s) doit etre strictement posterieure a son debut (%s)."
                        .formatted(end.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                start.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)));
    }
}
