package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.shared.exception.DomainException;

/**
 * Coeur de la machine a etats : toute transition non autorisee explicitement
 * leve cette exception. Elle rend IMPOSSIBLE de faire passer une reservation
 * de TERMINEE a CONFIRMEE, d'annuler une reservation en attente, etc.
 */
public final class InvalidBookingTransitionException extends DomainException {

    private InvalidBookingTransitionException(String message) {
        super(message);
    }

    public static InvalidBookingTransitionException between(BookingStatus from, BookingStatus to) {
        return new InvalidBookingTransitionException(
                "Transition interdite : %s -> %s.".formatted(from.value(), to.value()));
    }
}
