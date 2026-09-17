package fr.dllv.booking.domain.booking.valueobject;

import fr.dllv.booking.domain.booking.exception.InvalidTimeSlotException;
import org.junit.jupiter.api.Test;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeSlotTest {

    private TimeSlot slot(String start, String end) {
        return TimeSlot.create(at(start), at(end));
    }

    @Test
    void it_computes_duration_in_minutes() {
        assertThat(slot("2026-07-10 10:00", "2026-07-10 11:30").durationInMinutes()).isEqualTo(90);
    }

    @Test
    void it_rejects_an_end_before_start() {
        assertThatThrownBy(() -> slot("2026-07-10 11:00", "2026-07-10 10:00"))
                .isInstanceOf(InvalidTimeSlotException.class);
    }

    @Test
    void it_rejects_a_zero_length_slot() {
        assertThatThrownBy(() -> slot("2026-07-10 10:00", "2026-07-10 10:00"))
                .isInstanceOf(InvalidTimeSlotException.class);
    }

    @Test
    void overlapping_slots_are_detected() {
        TimeSlot a = slot("2026-07-10 10:00", "2026-07-10 11:00");
        TimeSlot b = slot("2026-07-10 10:30", "2026-07-10 11:30");

        assertThat(a.overlaps(b)).isTrue();
        assertThat(b.overlaps(a)).isTrue();
    }

    @Test
    void adjacent_slots_do_not_overlap() {
        // Intervalle demi-ouvert : 10-11 et 11-12 se touchent mais ne se chevauchent pas.
        TimeSlot a = slot("2026-07-10 10:00", "2026-07-10 11:00");
        TimeSlot b = slot("2026-07-10 11:00", "2026-07-10 12:00");

        assertThat(a.overlaps(b)).isFalse();
    }

    @Test
    void disjoint_slots_do_not_overlap() {
        TimeSlot a = slot("2026-07-10 10:00", "2026-07-10 11:00");
        TimeSlot b = slot("2026-07-10 14:00", "2026-07-10 15:00");

        assertThat(a.overlaps(b)).isFalse();
    }

    @Test
    void it_knows_when_it_is_in_the_past() {
        TimeSlot slot = slot("2026-07-10 10:00", "2026-07-10 11:00");

        assertThat(slot.isInPast(at("2026-07-10 10:00").plusSeconds(1))).isTrue();
        assertThat(slot.isInPast(at("2026-07-10 10:00").minusSeconds(1))).isFalse();
    }

    @Test
    void minutes_until_start_is_negative_once_started() {
        TimeSlot slot = slot("2026-07-10 10:00", "2026-07-10 11:00");

        assertThat(slot.minutesUntilStart(at("2026-07-10 09:00"))).isEqualTo(60);
        assertThat(slot.minutesUntilStart(at("2026-07-10 10:30"))).isEqualTo(-30);
    }
}
