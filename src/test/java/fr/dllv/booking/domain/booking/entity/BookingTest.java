package fr.dllv.booking.domain.booking.entity;

import fr.dllv.booking.domain.booking.exception.CannotCancelBookingException;
import fr.dllv.booking.domain.booking.exception.InvalidBookingTransitionException;
import fr.dllv.booking.domain.booking.exception.NotWaitlistedException;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.CancellationPolicy;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import org.junit.jupiter.api.Test;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingTest {

    private Booking booking() {
        return booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);
    }

    private Booking booking(String start, String end, String requestedAt, boolean waitlisted) {
        return Booking.request(
                BookingId.generate(),
                ResourceId.generate(),
                AttendeeId.generate(),
                TimeSlot.create(at(start), at(end)),
                at(requestedAt),
                waitlisted);
    }

    @Test
    void a_new_booking_starts_pending() {
        assertThat(booking().status()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void nominal_lifecycle_pending_confirmed_completed() {
        Booking booking = booking();

        booking.confirm();
        assertThat(booking.status()).isEqualTo(BookingStatus.CONFIRMED);

        booking.complete();
        assertThat(booking.status()).isEqualTo(BookingStatus.COMPLETED);
    }

    @Test
    void pending_booking_can_expire() {
        Booking booking = booking();

        booking.expire();

        assertThat(booking.status()).isEqualTo(BookingStatus.EXPIRED);
    }

    @Test
    void cancelling_more_than_24h_before_is_free() {
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);
        booking.confirm();

        booking.cancel(CancellationPolicy.defaults(), at("2026-07-08 10:00"));

        assertThat(booking.status()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void cancelling_within_24h_incurs_a_penalty() {
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);
        booking.confirm();

        booking.cancel(CancellationPolicy.defaults(), at("2026-07-09 20:00"));

        assertThat(booking.status()).isEqualTo(BookingStatus.CANCELLED_WITH_PENALTY);
    }

    @Test
    void cannot_cancel_a_booking_whose_slot_has_passed() {
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);
        booking.confirm();

        assertThatThrownBy(() -> booking.cancel(CancellationPolicy.defaults(), at("2026-07-10 12:00")))
                .isInstanceOf(CannotCancelBookingException.class);
    }

    @Test
    void forbidden_transition_completing_a_pending_booking_throws() {
        // EN_ATTENTE -> TERMINEE est interdit.
        assertThatThrownBy(() -> booking().complete())
                .isInstanceOf(InvalidBookingTransitionException.class);
    }

    @Test
    void forbidden_transition_cancelling_a_pending_booking_throws() {
        // EN_ATTENTE -> ANNULEE est interdit (l'annulation part de CONFIRMEE).
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);

        assertThatThrownBy(() -> booking.cancel(CancellationPolicy.defaults(), at("2026-07-08 10:00")))
                .isInstanceOf(InvalidBookingTransitionException.class);
    }

    @Test
    void cannot_reconfirm_a_completed_booking() {
        Booking booking = booking();
        booking.confirm();
        booking.complete();

        assertThatThrownBy(booking::confirm).isInstanceOf(InvalidBookingTransitionException.class);
    }

    @Test
    void a_waitlisted_booking_can_be_promoted() {
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", true);

        booking.promoteFromWaitlist();

        assertThat(booking.status()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void a_non_waitlisted_booking_cannot_be_promoted() {
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);

        assertThatThrownBy(booking::promoteFromWaitlist).isInstanceOf(NotWaitlistedException.class);
    }

    @Test
    void expirability_depends_on_pending_status_and_delay() {
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);

        // 15 min de delai : a 09:20 c'est expirable, a 09:10 non.
        assertThat(booking.isExpirable(at("2026-07-01 09:20"), 15)).isTrue();
        assertThat(booking.isExpirable(at("2026-07-01 09:10"), 15)).isFalse();
    }

    @Test
    void a_confirmed_booking_is_never_expirable() {
        Booking booking = booking("2026-07-10 10:00", "2026-07-10 11:00", "2026-07-01 09:00", false);
        booking.confirm();

        assertThat(booking.isExpirable(at("2026-07-01 12:00"), 15)).isFalse();
    }
}
