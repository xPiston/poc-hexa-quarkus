package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.domain.shared.exception.DomainException;

import java.time.format.DateTimeFormatter;

public final class BookingTooFarInAdvanceException extends DomainException {

    private BookingTooFarInAdvanceException(String message) {
        super(message);
    }

    public static BookingTooFarInAdvanceException forSlot(TimeSlot slot, int maxDaysAhead) {
        return new BookingTooFarInAdvanceException(
                "Impossible de reserver a plus de %d jour(s) : le creneau debute a %s."
                        .formatted(maxDaysAhead, slot.start().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)));
    }
}
