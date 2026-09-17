package fr.dllv.booking.domain.booking.port.out;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Port sortant : persistance des reservations.
 *
 * L'interface est exprimee dans le VOCABULAIRE DU DOMAINE (Booking, TimeSlot),
 * pas dans celui d'une techno. Le domaine ignore totalement s'il y a derriere
 * du PostgreSQL, une table en memoire ou une API distante.
 *
 * Au moins deux implementations dans ce POC (interchangeables) :
 *   - JpaBookingRepository (PostgreSQL, prod / integration)
 *   - InMemoryBookingRepository (Map Java, tests d'application ultra rapides)
 */
public interface BookingRepository {

    void save(Booking booking);

    Optional<Booking> ofId(BookingId id);

    /**
     * Reservations (tous statuts) de la ressource dont le creneau chevauche
     * celui passe en argument. Le use case y applique la regle de capacite.
     */
    List<Booking> overlapping(ResourceId resourceId, TimeSlot slot);

    /**
     * Reservations confirmees restantes sur la ressource, pour recalculer la
     * disponibilite lors d'une promotion de liste d'attente.
     */
    List<Booking> confirmedForResource(ResourceId resourceId);

    /**
     * Demandes EN_ATTENTE en liste d'attente sur la ressource.
     */
    List<Booking> waitlistedForResource(ResourceId resourceId);

    /**
     * Reservations EN_ATTENTE demandees avant l'instant donne (candidates a
     * l'expiration par le scheduler).
     */
    List<Booking> pendingRequestedBefore(OffsetDateTime threshold);

    /**
     * Toutes les reservations d'un participant (pour l'espace "mes reservations").
     */
    List<Booking> forAttendee(AttendeeId attendeeId);
}
