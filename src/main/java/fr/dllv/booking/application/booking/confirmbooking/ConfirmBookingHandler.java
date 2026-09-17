package fr.dllv.booking.application.booking.confirmbooking;

import fr.dllv.booking.application.booking.exception.BookingNotFoundException;
import fr.dllv.booking.application.booking.exception.ResourceNotFoundException;
import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.exception.OverlappingBookingException;
import fr.dllv.booking.domain.booking.port.in.ConfirmBooking;
import fr.dllv.booking.domain.booking.port.in.command.ConfirmBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.port.out.ResourceRepository;
import fr.dllv.booking.domain.booking.service.SlotAvailabilityChecker;
import fr.dllv.booking.domain.booking.valueobject.BookingId;

import java.util.List;

/**
 * Use case ConfirmBooking (EN_ATTENTE -> CONFIRMEE).
 *
 * La disponibilite est RE-VERIFIEE au moment de la confirmation : une creation
 * ne pose qu'un "hold" EN_ATTENTE qui ne consomme pas la capacite. Deux
 * personnes peuvent donc tenir le meme creneau ; la premiere qui confirme
 * gagne, la seconde recoit OverlappingBookingException. C'est un modele
 * optimiste, realiste et entierement teste.
 */
public final class ConfirmBookingHandler implements ConfirmBooking {

    private final BookingRepository bookings;
    private final ResourceRepository resources;
    private final SlotAvailabilityChecker availability;

    public ConfirmBookingHandler(BookingRepository bookings, ResourceRepository resources,
            SlotAvailabilityChecker availability) {
        this.bookings = bookings;
        this.resources = resources;
        this.availability = availability;
    }

    @Override
    public BookingResult handle(ConfirmBookingCommand command) {
        BookingId bookingId = BookingId.fromString(command.bookingId());

        Booking booking = bookings.ofId(bookingId)
                .orElseThrow(() -> BookingNotFoundException.withId(bookingId));

        Resource resource = resources.ofId(booking.resourceId())
                .orElseThrow(() -> ResourceNotFoundException.withId(booking.resourceId()));

        // Reservations concurrentes sur le creneau, en excluant la reservation
        // que l'on est justement en train de confirmer.
        List<Booking> others = bookings.overlapping(booking.resourceId(), booking.slot()).stream()
                .filter(b -> !b.id().equals(bookingId))
                .toList();

        if (!availability.isAvailable(resource, booking.slot(), others)) {
            throw OverlappingBookingException.on(booking.resourceId(), booking.slot());
        }

        booking.confirm();
        bookings.save(booking);

        return BookingResult.fromBooking(booking);
    }
}
