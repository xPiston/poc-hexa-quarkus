package fr.dllv.booking.domain.booking.port.in.result;

import fr.dllv.booking.domain.booking.entity.Booking;

/**
 * Resultat neutre d'un use case de creation/confirmation. On expose des
 * scalaires (et non l'entite Booking) pour que la couche de presentation
 * ne depende JAMAIS de l'agregat interne.
 */
public record BookingResult(String bookingId, String status, boolean waitlisted) {

    public static BookingResult fromBooking(Booking booking) {
        return new BookingResult(booking.id().toString(), booking.status().value(), booking.isWaitlisted());
    }
}
