package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.domain.shared.exception.DomainException;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public final class BookingInThePastException extends DomainException {

    private BookingInThePastException(String message) {
        super(message);
    }

    public static BookingInThePastException forSlot(TimeSlot slot, OffsetDateTime now) {
        return new BookingInThePastException(
                "Impossible de reserver dans le passe : le creneau debute a %s alors qu'il est %s."
                        .formatted(slot.start().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)));
    }
}
