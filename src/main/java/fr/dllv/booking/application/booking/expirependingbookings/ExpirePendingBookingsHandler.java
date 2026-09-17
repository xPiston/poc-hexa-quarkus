package fr.dllv.booking.application.booking.expirependingbookings;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.in.ExpirePendingBookings;
import fr.dllv.booking.domain.booking.port.in.result.ExpirationResult;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.port.out.Clock;
import fr.dllv.booking.domain.booking.valueobject.BookingConstraints;

import java.time.OffsetDateTime;

/**
 * Use case ExpirePendingBookings (EN_ATTENTE -> EXPIREE).
 *
 * Declenche par un adapter entrant NON-HTTP : la commande CLI
 * booking:expire-pending, planifiee par le scheduler. Meme coeur, adapter
 * different : c'est la preuve "un use case / plusieurs adapters entrants".
 */
public final class ExpirePendingBookingsHandler implements ExpirePendingBookings {

    private final BookingRepository bookings;
    private final Clock clock;
    private final BookingConstraints constraints;

    public ExpirePendingBookingsHandler(BookingRepository bookings, Clock clock, BookingConstraints constraints) {
        this.bookings = bookings;
        this.clock = clock;
        this.constraints = constraints;
    }

    @Override
    public ExpirationResult handle() {
        OffsetDateTime now = clock.now();
        OffsetDateTime threshold = now.minusMinutes(constraints.pendingExpirationMinutes());

        int expired = 0;

        for (Booking booking : bookings.pendingRequestedBefore(threshold)) {
            if (booking.isExpirable(now, constraints.pendingExpirationMinutes())) {
                booking.expire();
                bookings.save(booking);
                expired++;
            }
        }

        return new ExpirationResult(expired);
    }
}
