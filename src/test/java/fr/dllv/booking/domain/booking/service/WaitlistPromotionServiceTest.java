package fr.dllv.booking.domain.booking.service;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThat;

class WaitlistPromotionServiceTest {

    private WaitlistPromotionService service;
    private ResourceId resourceId;
    private Resource resource;
    private TimeSlot slot;

    @BeforeEach
    void setUp() {
        service = new WaitlistPromotionService(new SlotAvailabilityChecker());
        resourceId = ResourceId.generate();
        resource = Resource.create(resourceId, "Salle", 1);
        slot = TimeSlot.create(at("2026-07-10 10:00"), at("2026-07-10 11:00"));
    }

    private Booking waitlisted(String requestedAt, TimeSlot slotOverride) {
        return Booking.request(BookingId.generate(), resourceId, AttendeeId.generate(),
                slotOverride != null ? slotOverride : slot, at(requestedAt), true);
    }

    private Booking waitlisted(String requestedAt) {
        return waitlisted(requestedAt, null);
    }

    @Test
    void it_promotes_the_earliest_waitlisted_candidate() {
        Booking later = waitlisted("2026-07-02 09:00");
        Booking earlier = waitlisted("2026-07-01 09:00");

        Optional<Booking> promoted = service.promoteNext(resource, slot, List.of(), List.of(later, earlier));

        assertThat(promoted).contains(earlier);
        assertThat(earlier.status()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(later.status()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void it_returns_empty_when_no_candidate_overlaps_the_freed_slot() {
        Booking elsewhere = waitlisted("2026-07-01 09:00",
                TimeSlot.create(at("2026-07-10 14:00"), at("2026-07-10 15:00")));

        Optional<Booking> promoted = service.promoteNext(resource, slot, List.of(), List.of(elsewhere));

        assertThat(promoted).isEmpty();
        assertThat(elsewhere.status()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void it_does_not_promote_when_capacity_is_still_full() {
        // Une reservation confirmee occupe deja la capacite de 1 -> pas de promotion.
        Booking stillConfirmed = Booking.request(BookingId.generate(), resourceId, AttendeeId.generate(), slot,
                at("2026-07-01 08:00"));
        stillConfirmed.confirm();

        Booking candidate = waitlisted("2026-07-01 09:00");

        Optional<Booking> promoted = service.promoteNext(resource, slot, List.of(stillConfirmed), List.of(candidate));

        assertThat(promoted).isEmpty();
        assertThat(candidate.status()).isEqualTo(BookingStatus.PENDING);
    }
}
