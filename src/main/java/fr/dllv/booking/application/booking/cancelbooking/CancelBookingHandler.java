package fr.dllv.booking.application.booking.cancelbooking;

import fr.dllv.booking.application.booking.exception.BookingNotFoundException;
import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.in.CancelBooking;
import fr.dllv.booking.domain.booking.port.in.PromoteFromWaitlist;
import fr.dllv.booking.domain.booking.port.in.command.CancelBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.PromoteFromWaitlistCommand;
import fr.dllv.booking.domain.booking.port.in.result.CancellationResult;
import fr.dllv.booking.domain.booking.port.in.result.PromotionResult;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.port.out.Clock;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.CancellationPolicy;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Use case CancelBooking.
 *
 * Compose un autre use case : apres une annulation reussie, il declenche
 * automatiquement la promotion de la liste d'attente via le PORT ENTRANT
 * PromoteFromWaitlist (et non le Handler concret) -> les use cases se composent
 * par leurs interfaces, exactement comme les adapters.
 */
public final class CancelBookingHandler implements CancelBooking {

    private final BookingRepository bookings;
    private final PromoteFromWaitlist promoteFromWaitlist;
    private final Clock clock;
    private final CancellationPolicy policy;

    public CancelBookingHandler(BookingRepository bookings, PromoteFromWaitlist promoteFromWaitlist, Clock clock,
            CancellationPolicy policy) {
        this.bookings = bookings;
        this.promoteFromWaitlist = promoteFromWaitlist;
        this.clock = clock;
        this.policy = policy;
    }

    @Override
    public CancellationResult handle(CancelBookingCommand command) {
        OffsetDateTime now = clock.now();
        BookingId bookingId = BookingId.fromString(command.bookingId());

        Booking booking = bookings.ofId(bookingId)
                .orElseThrow(() -> BookingNotFoundException.withId(bookingId));

        // Peut lever CannotCancelBookingException / InvalidBookingTransitionException.
        booking.cancel(policy, now);
        bookings.save(booking);

        // Une place vient de se liberer -> tentative de promotion automatique.
        PromotionResult promotion = promoteFromWaitlist.handle(new PromoteFromWaitlistCommand(
                booking.resourceId().toString(),
                booking.slot().start().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                booking.slot().end().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)));

        return new CancellationResult(
                booking.id().toString(),
                booking.status().value(),
                booking.status() == BookingStatus.CANCELLED_WITH_PENALTY,
                promotion.promotedBookingId());
    }
}
