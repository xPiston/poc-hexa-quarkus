package fr.dllv.booking.application.booking;

import fr.dllv.booking.application.booking.exception.ResourceNotFoundException;
import fr.dllv.booking.domain.booking.exception.BookingInThePastException;
import fr.dllv.booking.domain.booking.exception.OverlappingBookingException;
import fr.dllv.booking.domain.booking.port.in.command.ConfirmBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateBookingTest {

    @Test
    void cree_une_reservation_en_attente_quand_le_creneau_est_disponible() {
        BookingScenario scenario = new BookingScenario();
        ResourceId resourceId = scenario.withResource();

        BookingResult result = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(),
                AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z",
                "2026-07-05T11:00:00Z"));

        assertThat(result.status()).isEqualTo(BookingStatus.PENDING.value());
        assertThat(result.waitlisted()).isFalse();
        assertThat(scenario.bookings.ofId(BookingId.fromString(result.bookingId()))).isPresent();
    }

    @Test
    void refuse_un_creneau_dans_le_passe_avec_une_exception_metier_dediee() {
        BookingScenario scenario = new BookingScenario();
        ResourceId resourceId = scenario.withResource();

        assertThatThrownBy(() -> scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(),
                AttendeeId.generate().toString(),
                "2026-07-01T10:00:00Z",
                "2026-07-01T11:00:00Z")))
                .isInstanceOf(BookingInThePastException.class);
    }

    @Test
    void leve_overlapping_quand_la_ressource_est_complete_sans_liste_d_attente() {
        BookingScenario scenario = new BookingScenario();
        ResourceId resourceId = scenario.withResource(1);

        // 1ere reservation confirmee occupe la capacite.
        BookingResult first = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z"));
        scenario.confirm.handle(new ConfirmBookingCommand(first.bookingId()));

        // 2eme sur un creneau chevauchant, sans opt-in liste d'attente.
        assertThatThrownBy(() -> scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:30:00Z", "2026-07-05T11:30:00Z")))
                .isInstanceOf(OverlappingBookingException.class);
    }

    @Test
    void inscrit_en_liste_d_attente_quand_la_ressource_est_complete_et_opt_in_demande() {
        BookingScenario scenario = new BookingScenario();
        ResourceId resourceId = scenario.withResource(1);

        BookingResult first = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z"));
        scenario.confirm.handle(new ConfirmBookingCommand(first.bookingId()));

        BookingResult second = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:30:00Z", "2026-07-05T11:30:00Z", true));

        assertThat(second.waitlisted()).isTrue();
        assertThat(second.status()).isEqualTo(BookingStatus.PENDING.value());
    }

    @Test
    void leve_resource_not_found_pour_une_ressource_inconnue() {
        BookingScenario scenario = new BookingScenario();

        assertThatThrownBy(() -> scenario.create.handle(new CreateBookingCommand(
                ResourceId.generate().toString(),
                AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z",
                "2026-07-05T11:00:00Z")))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
