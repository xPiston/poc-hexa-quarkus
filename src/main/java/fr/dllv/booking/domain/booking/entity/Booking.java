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

import java.time.OffsetDateTime;

/**
 * Racine d'agregat du contexte Reservation.
 *
 * C'est le SEUL objet autorise a modifier son propre statut, et il le fait
 * exclusivement via `transitionTo()`, qui consulte la machine a etats
 * (BookingStatus). Toute transition illegale echoue par exception : il est
 * donc IMPOSSIBLE de placer une reservation dans un etat incoherent.
 *
 * L'entite ne connait rien de la persistance ni du framework web. Le
 * repository la rehydrate via `reconstitute()` et la relit via ses getters.
 */
public final class Booking {

    private final BookingId id;
    private final ResourceId resourceId;
    private final AttendeeId attendeeId;
    private final TimeSlot slot;
    private BookingStatus status;
    private final boolean waitlisted;
    private final OffsetDateTime requestedAt;

    private Booking(BookingId id, ResourceId resourceId, AttendeeId attendeeId, TimeSlot slot,
            BookingStatus status, boolean waitlisted, OffsetDateTime requestedAt) {
        this.id = id;
        this.resourceId = resourceId;
        this.attendeeId = attendeeId;
        this.slot = slot;
        this.status = status;
        this.waitlisted = waitlisted;
        this.requestedAt = requestedAt;
    }

    /**
     * Cree une nouvelle demande de reservation, toujours en EN_ATTENTE.
     *
     * La validation des contraintes (passe, duree, horizon) et de la
     * disponibilite (chevauchement/capacite) est faite AVANT par le use case,
     * car elle depend d'informations exterieures a l'agregat (l'horloge et les
     * autres reservations de la ressource). L'agregat, lui, garantit ses
     * invariants internes et sa machine a etats.
     *
     * @param waitlisted true si la demande entre directement en liste
     *                   d'attente (ressource complete + choix explicite)
     */
    public static Booking request(BookingId id, ResourceId resourceId, AttendeeId attendeeId, TimeSlot slot,
            OffsetDateTime requestedAt, boolean waitlisted) {
        return new Booking(id, resourceId, attendeeId, slot, BookingStatus.PENDING, waitlisted, requestedAt);
    }

    public static Booking request(BookingId id, ResourceId resourceId, AttendeeId attendeeId, TimeSlot slot,
            OffsetDateTime requestedAt) {
        return request(id, resourceId, attendeeId, slot, requestedAt, false);
    }

    /**
     * Rehydrate une reservation depuis le stockage (repository). Aucune regle
     * n'est rejouee : on reconstruit un etat qui a deja ete valide.
     */
    public static Booking reconstitute(BookingId id, ResourceId resourceId, AttendeeId attendeeId, TimeSlot slot,
            BookingStatus status, boolean waitlisted, OffsetDateTime requestedAt) {
        return new Booking(id, resourceId, attendeeId, slot, status, waitlisted, requestedAt);
    }

    public void confirm() {
        transitionTo(BookingStatus.CONFIRMED);
    }

    public void expire() {
        transitionTo(BookingStatus.EXPIRED);
    }

    public void complete() {
        transitionTo(BookingStatus.COMPLETED);
    }

    /**
     * Annule la reservation. Applique la penalite selon la politique fournie.
     *
     * @throws CannotCancelBookingException      si le creneau est deja passe/termine
     * @throws InvalidBookingTransitionException si la reservation n'est pas confirmee
     */
    public void cancel(CancellationPolicy policy, OffsetDateTime now) {
        if (slot.hasEndedBy(now) || status == BookingStatus.COMPLETED) {
            throw CannotCancelBookingException.alreadyPast(id);
        }

        BookingStatus target = policy.appliesPenalty(slot, now)
                ? BookingStatus.CANCELLED_WITH_PENALTY
                : BookingStatus.CANCELLED;

        transitionTo(target);
    }

    /**
     * Promeut une reservation depuis la liste d'attente (EN_ATTENTE -> CONFIRMEE).
     *
     * @throws NotWaitlistedException si la reservation n'etait pas en liste d'attente
     */
    public void promoteFromWaitlist() {
        if (!waitlisted) {
            throw NotWaitlistedException.forBooking(id);
        }

        transitionTo(BookingStatus.CONFIRMED);
    }

    /**
     * Une reservation EN_ATTENTE est expirable si elle n'a pas ete confirmee
     * dans le delai imparti depuis sa demande.
     */
    public boolean isExpirable(OffsetDateTime now, int expirationMinutes) {
        if (status != BookingStatus.PENDING) {
            return false;
        }

        OffsetDateTime deadline = requestedAt.plusMinutes(expirationMinutes);

        return !now.isBefore(deadline);
    }

    private void transitionTo(BookingStatus target) {
        if (!status.canTransitionTo(target)) {
            throw InvalidBookingTransitionException.between(status, target);
        }

        this.status = target;
    }

    public BookingId id() {
        return id;
    }

    public ResourceId resourceId() {
        return resourceId;
    }

    public AttendeeId attendeeId() {
        return attendeeId;
    }

    public TimeSlot slot() {
        return slot;
    }

    public BookingStatus status() {
        return status;
    }

    public boolean isWaitlisted() {
        return waitlisted;
    }

    public boolean isConfirmed() {
        return status == BookingStatus.CONFIRMED;
    }

    public OffsetDateTime requestedAt() {
        return requestedAt;
    }
}
