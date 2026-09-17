package fr.dllv.booking.application.booking;

import fr.dllv.booking.domain.booking.exception.CannotCancelBookingException;
import fr.dllv.booking.domain.booking.port.in.command.CancelBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.ConfirmBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;
import fr.dllv.booking.domain.booking.port.in.result.CancellationResult;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import org.junit.jupiter.api.Test;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CancelBookingTest {

    private record ConfirmedBooking(BookingScenario scenario, String bookingId) {
    }

    private ConfirmedBooking aConfirmedBooking(String now, String start, String end) {
        BookingScenario scenario = new BookingScenario(now);
        ResourceId resourceId = scenario.withResource(1);

        BookingResult created = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(), start, end));
        scenario.confirm.handle(new ConfirmBookingCommand(created.bookingId()));

        return new ConfirmedBooking(scenario, created.bookingId());
    }

    @Test
    void annule_sans_penalite_a_plus_de_24h_du_creneau() {
        // now = 2 jours avant le creneau -> annulation libre.
        ConfirmedBooking booking = aConfirmedBooking("2026-07-03 09:00",
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z");

        CancellationResult result = booking.scenario.cancel.handle(new CancelBookingCommand(booking.bookingId));

        assertThat(result.status()).isEqualTo(BookingStatus.CANCELLED.value());
        assertThat(result.penaltyApplied()).isFalse();
    }

    @Test
    void annule_avec_penalite_a_moins_de_24h_du_creneau() {
        // now = quelques heures avant le creneau -> penalite.
        ConfirmedBooking booking = aConfirmedBooking("2026-07-05 08:00",
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z");

        CancellationResult result = booking.scenario.cancel.handle(new CancelBookingCommand(booking.bookingId));

        assertThat(result.status()).isEqualTo(BookingStatus.CANCELLED_WITH_PENALTY.value());
        assertThat(result.penaltyApplied()).isTrue();
    }

    @Test
    void interdit_d_annuler_une_reservation_dont_le_creneau_est_passe() {
        // On reserve et confirme AVANT le creneau...
        ConfirmedBooking booking = aConfirmedBooking("2026-07-03 09:00",
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z");

        // ...puis le temps passe : on est maintenant apres la fin du creneau.
        booking.scenario.clock.setTo(at("2026-07-05 12:00"));

        assertThatThrownBy(() -> booking.scenario.cancel.handle(new CancelBookingCommand(booking.bookingId)))
                .isInstanceOf(CannotCancelBookingException.class);
    }

    @Test
    void promeut_automatiquement_le_premier_en_liste_d_attente_et_le_notifie() {
        BookingScenario scenario = new BookingScenario("2026-07-03 09:00");
        ResourceId resourceId = scenario.withResource(1);

        // Alice reserve et confirme.
        BookingResult alice = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z"));
        scenario.confirm.handle(new ConfirmBookingCommand(alice.bookingId()));

        // Bob s'inscrit en liste d'attente sur un creneau chevauchant.
        BookingResult bob = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z", true));
        assertThat(bob.waitlisted()).isTrue();

        // Alice annule -> Bob doit etre promu et notifie.
        CancellationResult result = scenario.cancel.handle(new CancelBookingCommand(alice.bookingId()));

        assertThat(result.promotedBookingId()).isEqualTo(bob.bookingId());
        assertThat(scenario.notifier.promotions()).contains(bob.bookingId());

        var promotedBooking = scenario.bookings.ofId(BookingId.fromString(bob.bookingId()));
        assertThat(promotedBooking).isPresent();
        assertThat(promotedBooking.get().status()).isEqualTo(BookingStatus.CONFIRMED);
    }
}
