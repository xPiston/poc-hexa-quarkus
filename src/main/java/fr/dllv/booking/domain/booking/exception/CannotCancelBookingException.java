package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.shared.exception.DomainException;

public final class CannotCancelBookingException extends DomainException {

    private CannotCancelBookingException(String message) {
        super(message);
    }

    public static CannotCancelBookingException alreadyPast(BookingId id) {
        return new CannotCancelBookingException(
                "Impossible d'annuler la reservation %s : son creneau est deja passe ou termine."
                        .formatted(id));
    }
}
