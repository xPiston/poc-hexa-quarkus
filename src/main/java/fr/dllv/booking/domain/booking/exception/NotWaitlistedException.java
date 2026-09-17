package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.shared.exception.DomainException;

public final class NotWaitlistedException extends DomainException {

    private NotWaitlistedException(String message) {
        super(message);
    }

    public static NotWaitlistedException forBooking(BookingId id) {
        return new NotWaitlistedException(
                "La reservation %s n'est pas en liste d'attente : elle ne peut pas etre promue."
                        .formatted(id));
    }
}
