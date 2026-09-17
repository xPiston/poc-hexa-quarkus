package fr.dllv.booking.application.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.BookingId;

/**
 * Exception APPLICATIVE (et non de domaine) : l'absence d'un agregat en base
 * n'est pas une violation de regle metier, c'est un probleme d'orchestration /
 * de ressource introuvable. Elle vit donc dans Application, pas dans Domain.
 */
public final class BookingNotFoundException extends RuntimeException {

    private BookingNotFoundException(String message) {
        super(message);
    }

    public static BookingNotFoundException withId(BookingId id) {
        return new BookingNotFoundException("Reservation introuvable : %s.".formatted(id));
    }
}
