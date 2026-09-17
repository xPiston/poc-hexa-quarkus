package fr.dllv.booking.domain.booking.valueobject;

import fr.dllv.booking.domain.booking.exception.BookingInThePastException;
import fr.dllv.booking.domain.booking.exception.BookingTooFarInAdvanceException;
import fr.dllv.booking.domain.booking.exception.InvalidBookingDurationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingConstraintsTest {

    private OffsetDateTime now;

    @BeforeEach
    void setUp() {
        now = at("2026-07-03 09:00");
    }

    private TimeSlot slot(String start, String end) {
        return TimeSlot.create(at(start), at(end));
    }

    @Test
    void a_valid_slot_passes() {
        assertThatCode(() -> BookingConstraints.defaults()
                .assertBookable(slot("2026-07-05 10:00", "2026-07-05 11:00"), now))
                .doesNotThrowAnyException();
    }

    @Test
    void it_rejects_a_slot_in_the_past() {
        assertThatThrownBy(() -> BookingConstraints.defaults()
                .assertBookable(slot("2026-07-01 10:00", "2026-07-01 11:00"), now))
                .isInstanceOf(BookingInThePastException.class);
    }

    @Test
    void it_rejects_a_slot_too_far_in_advance() {
        // defaults() autorise 30 jours ; ici +40 jours.
        assertThatThrownBy(() -> BookingConstraints.defaults()
                .assertBookable(slot("2026-08-15 10:00", "2026-08-15 11:00"), now))
                .isInstanceOf(BookingTooFarInAdvanceException.class);
    }

    @Test
    void it_rejects_a_slot_shorter_than_minimum() {
        // 10 min < 15 min minimum.
        assertThatThrownBy(() -> BookingConstraints.defaults()
                .assertBookable(slot("2026-07-05 10:00", "2026-07-05 10:10"), now))
                .isInstanceOf(InvalidBookingDurationException.class);
    }

    @Test
    void it_rejects_a_slot_longer_than_maximum() {
        // 9h > 8h maximum.
        assertThatThrownBy(() -> BookingConstraints.defaults()
                .assertBookable(slot("2026-07-05 08:00", "2026-07-05 17:00"), now))
                .isInstanceOf(InvalidBookingDurationException.class);
    }
}
