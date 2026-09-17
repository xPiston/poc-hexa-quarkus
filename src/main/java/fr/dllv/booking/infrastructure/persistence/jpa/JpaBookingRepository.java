package fr.dllv.booking.infrastructure.persistence.jpa;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.BookingRecord;
import jakarta.persistence.EntityManager;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Adapter sortant : implementation JPA/PostgreSQL du port BookingRepository.
 *
 * Interchangeable avec InMemoryBookingRepository (meme interface). C'est le
 * pendant Quarkus de DoctrineBookingRepository cote Symfony : meme contrat de
 * domaine, techno de persistance differente.
 *
 * PAS de demarcation transactionnelle ici : `save()` suppose une transaction
 * deja active, ouverte par l'adapter ENTRANT qui orchestre le use case
 * (ressource JAX-RS, commande CLI) - exactement comme un seul flush() cote
 * Doctrine s'appuie sur la transaction Symfony/Doctrine ambiante.
 */
public final class JpaBookingRepository implements BookingRepository {

    private final EntityManager em;
    private final BookingMapper mapper;

    public JpaBookingRepository(EntityManager em, BookingMapper mapper) {
        this.em = em;
        this.mapper = mapper;
    }

    @Override
    public void save(Booking booking) {
        BookingRecord existing = em.find(BookingRecord.class, booking.id().toString());
        BookingRecord record = existing != null ? existing : new BookingRecord();
        mapper.applyToRecord(booking, record);
        em.merge(record);
        em.flush();
    }

    @Override
    public Optional<Booking> ofId(BookingId id) {
        BookingRecord record = em.find(BookingRecord.class, id.toString());
        return Optional.ofNullable(record).map(mapper::toDomain);
    }

    @Override
    public List<Booking> overlapping(ResourceId resourceId, TimeSlot slot) {
        // Chevauchement demi-ouvert : starts_at < slot.end ET ends_at > slot.start.
        List<BookingRecord> records = em.createQuery(
                        "select b from BookingRecord b where b.resourceId = :rid "
                                + "and b.startsAt < :end and b.endsAt > :start",
                        BookingRecord.class)
                .setParameter("rid", resourceId.toString())
                .setParameter("start", slot.start())
                .setParameter("end", slot.end())
                .getResultList();

        return mapMany(records);
    }

    @Override
    public List<Booking> confirmedForResource(ResourceId resourceId) {
        List<BookingRecord> records = em.createQuery(
                        "select b from BookingRecord b where b.resourceId = :rid and b.status = :status",
                        BookingRecord.class)
                .setParameter("rid", resourceId.toString())
                .setParameter("status", BookingStatus.CONFIRMED.value())
                .getResultList();

        return mapMany(records);
    }

    @Override
    public List<Booking> waitlistedForResource(ResourceId resourceId) {
        List<BookingRecord> records = em.createQuery(
                        "select b from BookingRecord b where b.resourceId = :rid and b.waitlisted = true "
                                + "and b.status = :status order by b.requestedAt asc",
                        BookingRecord.class)
                .setParameter("rid", resourceId.toString())
                .setParameter("status", BookingStatus.PENDING.value())
                .getResultList();

        return mapMany(records);
    }

    @Override
    public List<Booking> pendingRequestedBefore(OffsetDateTime threshold) {
        List<BookingRecord> records = em.createQuery(
                        "select b from BookingRecord b where b.status = :status and b.requestedAt < :threshold",
                        BookingRecord.class)
                .setParameter("status", BookingStatus.PENDING.value())
                .setParameter("threshold", threshold)
                .getResultList();

        return mapMany(records);
    }

    @Override
    public List<Booking> forAttendee(AttendeeId attendeeId) {
        List<BookingRecord> records = em.createQuery(
                        "select b from BookingRecord b where b.attendeeId = :aid order by b.startsAt asc",
                        BookingRecord.class)
                .setParameter("aid", attendeeId.toString())
                .getResultList();

        return mapMany(records);
    }

    private List<Booking> mapMany(List<BookingRecord> records) {
        return records.stream().map(mapper::toDomain).toList();
    }
}
