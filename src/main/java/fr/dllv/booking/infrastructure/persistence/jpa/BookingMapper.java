package fr.dllv.booking.infrastructure.persistence.jpa;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.BookingRecord;

/**
 * Couture (anti-corruption) entre le record JPA et l'agregat de domaine.
 * Le domaine reste ignorant de JPA/Hibernate, le record reste ignorant des
 * regles metier.
 */
public final class BookingMapper {

    public Booking toDomain(BookingRecord record) {
        return Booking.reconstitute(
                BookingId.fromString(record.id),
                ResourceId.fromString(record.resourceId),
                AttendeeId.fromString(record.attendeeId),
                TimeSlot.create(record.startsAt, record.endsAt),
                BookingStatus.fromValue(record.status),
                record.waitlisted,
                record.requestedAt);
    }

    public void applyToRecord(Booking booking, BookingRecord record) {
        record.id = booking.id().toString();
        record.resourceId = booking.resourceId().toString();
        record.attendeeId = booking.attendeeId().toString();
        record.startsAt = booking.slot().start();
        record.endsAt = booking.slot().end();
        record.status = booking.status().value();
        record.waitlisted = booking.isWaitlisted();
        record.requestedAt = booking.requestedAt();
    }
}
