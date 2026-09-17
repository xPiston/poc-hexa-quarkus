package fr.dllv.booking.application.booking;

import fr.dllv.booking.domain.booking.exception.OverlappingBookingException;
import fr.dllv.booking.domain.booking.port.in.command.ConfirmBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConfirmBookingTest {

    @Test
    void confirme_une_reservation_en_attente() {
        BookingScenario scenario = new BookingScenario();
        ResourceId resourceId = scenario.withResource();

        BookingResult created = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z"));

        BookingResult confirmed = scenario.confirm.handle(new ConfirmBookingCommand(created.bookingId()));

        assertThat(confirmed.status()).isEqualTo(BookingStatus.CONFIRMED.value());
    }

    @Test
    void empeche_la_confirmation_quand_un_concurrent_a_confirme_le_meme_creneau_en_premier() {
        BookingScenario scenario = new BookingScenario();
        ResourceId resourceId = scenario.withResource(1);

        // Deux "holds" EN_ATTENTE sur le meme creneau (autorise : un hold ne
        // consomme pas la capacite).
        BookingResult alice = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z"));
        BookingResult bob = scenario.create.handle(new CreateBookingCommand(
                resourceId.toString(), AttendeeId.generate().toString(),
                "2026-07-05T10:00:00Z", "2026-07-05T11:00:00Z", true));

        // Alice confirme en premier -> OK.
        scenario.confirm.handle(new ConfirmBookingCommand(alice.bookingId()));

        // Bob tente de confirmer -> capacite deja prise.
        assertThatThrownBy(() -> scenario.confirm.handle(new ConfirmBookingCommand(bob.bookingId())))
                .isInstanceOf(OverlappingBookingException.class);
    }
}
