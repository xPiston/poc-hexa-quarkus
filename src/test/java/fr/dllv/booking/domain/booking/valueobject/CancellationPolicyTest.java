package fr.dllv.booking.domain.booking.valueobject;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThat;

class CancellationPolicyTest {

    private TimeSlot slotStartingAt(String start) {
        OffsetDateTime startAt = at(start);
        return TimeSlot.create(startAt, startAt.plusHours(1));
    }

    @Test
    void no_penalty_when_cancelling_well_before_threshold() {
        CancellationPolicy policy = CancellationPolicy.defaults(); // 24h
        TimeSlot slot = slotStartingAt("2026-07-10 10:00");
        OffsetDateTime now = at("2026-07-08 10:00"); // 48h avant

        assertThat(policy.appliesPenalty(slot, now)).isFalse();
    }

    @Test
    void penalty_when_cancelling_within_threshold() {
        CancellationPolicy policy = CancellationPolicy.defaults(); // 24h
        TimeSlot slot = slotStartingAt("2026-07-10 10:00");
        OffsetDateTime now = at("2026-07-09 20:00"); // 14h avant

        assertThat(policy.appliesPenalty(slot, now)).isTrue();
    }

    @Test
    void boundary_exactly_at_threshold_has_no_penalty() {
        CancellationPolicy policy = CancellationPolicy.withThresholdHours(24);
        TimeSlot slot = slotStartingAt("2026-07-10 10:00");
        OffsetDateTime now = at("2026-07-09 10:00"); // pile 24h avant

        // minutesUntilStart == 1440, seuil == 1440 -> 1440 < 1440 est faux -> pas de penalite.
        assertThat(policy.appliesPenalty(slot, now)).isFalse();
    }
}
