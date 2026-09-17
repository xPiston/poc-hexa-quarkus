package fr.dllv.booking.infrastructure.persistence.inmemory;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Adapter sortant : implementation du port BookingRepository en MEMOIRE.
 *
 * Aucune dependance framework -> utilisable dans les tests d'application
 * "ultra rapides" et comme preuve d'interchangeabilite face a
 * JpaBookingRepository (meme interface, techno radicalement differente).
 */
public final class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    @Override
    public void save(Booking booking) {
        bookings.put(booking.id().toString(), booking);
    }

    @Override
    public Optional<Booking> ofId(BookingId id) {
        return Optional.ofNullable(bookings.get(id.toString()));
    }

    @Override
    public List<Booking> overlapping(ResourceId resourceId, TimeSlot slot) {
        return filter(b -> b.resourceId().equals(resourceId) && b.slot().overlaps(slot));
    }

    @Override
    public List<Booking> confirmedForResource(ResourceId resourceId) {
        return filter(b -> b.resourceId().equals(resourceId) && b.status() == BookingStatus.CONFIRMED);
    }

    @Override
    public List<Booking> waitlistedForResource(ResourceId resourceId) {
        return filter(b -> b.resourceId().equals(resourceId) && b.isWaitlisted()
                && b.status() == BookingStatus.PENDING);
    }

    @Override
    public List<Booking> pendingRequestedBefore(OffsetDateTime threshold) {
        return filter(b -> b.status() == BookingStatus.PENDING && b.requestedAt().isBefore(threshold));
    }

    @Override
    public List<Booking> forAttendee(AttendeeId attendeeId) {
        return filter(b -> b.attendeeId().equals(attendeeId));
    }

    private List<Booking> filter(Predicate<Booking> predicate) {
        return bookings.values().stream().filter(predicate).toList();
    }
}
