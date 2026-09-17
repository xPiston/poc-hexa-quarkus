package fr.dllv.booking.domain.booking.valueobject;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BookingStatusTest {

    @Test
    void pending_can_only_become_confirmed_or_expired() {
        assertThat(BookingStatus.PENDING.canTransitionTo(BookingStatus.CONFIRMED)).isTrue();
        assertThat(BookingStatus.PENDING.canTransitionTo(BookingStatus.EXPIRED)).isTrue();

        assertThat(BookingStatus.PENDING.canTransitionTo(BookingStatus.COMPLETED)).isFalse();
        assertThat(BookingStatus.PENDING.canTransitionTo(BookingStatus.CANCELLED)).isFalse();
    }

    @Test
    void confirmed_can_be_completed_or_cancelled() {
        assertThat(BookingStatus.CONFIRMED.canTransitionTo(BookingStatus.COMPLETED)).isTrue();
        assertThat(BookingStatus.CONFIRMED.canTransitionTo(BookingStatus.CANCELLED)).isTrue();
        assertThat(BookingStatus.CONFIRMED.canTransitionTo(BookingStatus.CANCELLED_WITH_PENALTY)).isTrue();

        assertThat(BookingStatus.CONFIRMED.canTransitionTo(BookingStatus.EXPIRED)).isFalse();
        assertThat(BookingStatus.CONFIRMED.canTransitionTo(BookingStatus.PENDING)).isFalse();
    }

    @Test
    void terminal_states_allow_no_transition() {
        for (BookingStatus status : new BookingStatus[] {
                BookingStatus.COMPLETED, BookingStatus.CANCELLED, BookingStatus.CANCELLED_WITH_PENALTY,
                BookingStatus.EXPIRED }) {
            assertThat(status.isFinal()).as(status.value() + " devrait etre terminal").isTrue();
            assertThat(status.allowedTransitions()).isEmpty();
        }
    }

    @Test
    void cancelled_helper() {
        assertThat(BookingStatus.CANCELLED.isCancelled()).isTrue();
        assertThat(BookingStatus.CANCELLED_WITH_PENALTY.isCancelled()).isTrue();
        assertThat(BookingStatus.CONFIRMED.isCancelled()).isFalse();
    }
}
