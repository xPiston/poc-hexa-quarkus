package fr.dllv.booking.domain.booking.service;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThat;

class SlotAvailabilityCheckerTest {

    private SlotAvailabilityChecker checker;
    private ResourceId resourceId;

    @BeforeEach
    void setUp() {
        checker = new SlotAvailabilityChecker();
        resourceId = ResourceId.generate();
    }

    private TimeSlot slot(String start, String end) {
        return TimeSlot.create(at(start), at(end));
    }

    private Booking confirmedBooking(TimeSlot slot) {
        Booking booking = Booking.request(BookingId.generate(), resourceId, AttendeeId.generate(), slot,
                at("2026-07-01 09:00"));
        booking.confirm();
        return booking;
    }

    @Test
    void slot_is_available_when_no_booking_overlaps() {
        Resource resource = Resource.create(resourceId, "Salle", 1);
        List<Booking> existing = List.of(confirmedBooking(slot("2026-07-10 14:00", "2026-07-10 15:00")));

        assertThat(checker.isAvailable(resource, slot("2026-07-10 10:00", "2026-07-10 11:00"), existing)).isTrue();
    }

    @Test
    void slot_is_unavailable_when_capacity_one_is_taken() {
        Resource resource = Resource.create(resourceId, "Salle", 1);
        List<Booking> existing = List.of(confirmedBooking(slot("2026-07-10 10:30", "2026-07-10 11:30")));

        assertThat(checker.isAvailable(resource, slot("2026-07-10 10:00", "2026-07-10 11:00"), existing)).isFalse();
    }

    @Test
    void pending_bookings_do_not_consume_capacity() {
        Resource resource = Resource.create(resourceId, "Salle", 1);

        // Reservation qui chevauche mais reste EN_ATTENTE -> ne compte pas.
        Booking pending = Booking.request(BookingId.generate(), resourceId, AttendeeId.generate(),
                slot("2026-07-10 10:30", "2026-07-10 11:30"), at("2026-07-01 09:00"));

        assertThat(checker.isAvailable(resource, slot("2026-07-10 10:00", "2026-07-10 11:00"), List.of(pending)))
                .isTrue();
    }

    @Test
    void capacity_greater_than_one_allows_concurrent_bookings() {
        Resource resource = Resource.create(resourceId, "Court partage", 2);
        TimeSlot slot = slot("2026-07-10 10:00", "2026-07-10 11:00");

        List<Booking> one = List.of(confirmedBooking(slot("2026-07-10 10:00", "2026-07-10 11:00")));
        assertThat(checker.isAvailable(resource, slot, one)).isTrue();

        List<Booking> two = List.of(
                confirmedBooking(slot("2026-07-10 10:00", "2026-07-10 11:00")),
                confirmedBooking(slot("2026-07-10 10:15", "2026-07-10 10:45")));
        assertThat(checker.isAvailable(resource, slot, two)).isFalse();
    }
}
