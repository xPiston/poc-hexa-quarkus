package fr.dllv.booking.application.booking;

import fr.dllv.booking.domain.booking.port.in.command.ConfirmBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;
import fr.dllv.booking.domain.booking.port.in.result.ExpirationResult;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class ExpirePendingBookingsTest {

    @Test
    void expire_les_reservations_en_attente_au_dela_du_delai_et_laisse_les_autres() {
        // Delai d'expiration par defaut : 15 min.
        BookingScenario scenario = new BookingScenario("2026-07-03 09:00");
        ResourceId resourceId = scenario.withResource();

        // Un hold cree a 09:00.
        BookingResult stale = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z"));

        // On avance l'horloge de 20 min -> le hold devient expirable.
        scenario.clock.advance(Duration.ofMinutes(20));

        // Un second hold cree "maintenant" (09:20) ne doit PAS expirer.
        BookingResult fresh = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-06T10:00:00Z", "2026-07-06T11:00:00Z"));

        ExpirationResult result = scenario.expire.handle();

        assertThat(result.expiredCount()).isEqualTo(1);

        var staleBooking = scenario.bookings.ofId(BookingId.fromString(stale.bookingId()));
        var freshBooking = scenario.bookings.ofId(BookingId.fromString(fresh.bookingId()));

        assertThat(staleBooking).isPresent();
        assertThat(staleBooking.get().status()).isEqualTo(BookingStatus.EXPIRED);
        assertThat(freshBooking).isPresent();
        assertThat(freshBooking.get().status()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void n_expire_pas_une_reservation_confirmee() {
        BookingScenario scenario = new BookingScenario("2026-07-03 09:00");
        ResourceId resourceId = scenario.withResource();

        BookingResult created = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z"));
        scenario.confirm.handle(new ConfirmBookingCommand(created.bookingId()));

        scenario.clock.advance(Duration.ofHours(2));
        ExpirationResult result = scenario.expire.handle();

        assertThat(result.expiredCount()).isEqualTo(0);
        var booking = scenario.bookings.ofId(BookingId.fromString(created.bookingId()));
        assertThat(booking).isPresent();
        assertThat(booking.get().status()).isEqualTo(BookingStatus.CONFIRMED);
    }
}
