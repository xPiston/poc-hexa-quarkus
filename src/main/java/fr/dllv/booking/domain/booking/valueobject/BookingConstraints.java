package fr.dllv.booking.domain.booking.valueobject;

import fr.dllv.booking.domain.booking.exception.BookingInThePastException;
import fr.dllv.booking.domain.booking.exception.BookingTooFarInAdvanceException;
import fr.dllv.booking.domain.booking.exception.InvalidBookingDurationException;

import java.time.OffsetDateTime;

/**
 * Regles de VALIDITE d'un creneau a la reservation, regroupees en un seul
 * Value Object parametrable (au lieu de constantes disseminees).
 *
 *  - duree minimale / maximale
 *  - horizon maximal de reservation (X jours a l'avance)
 *  - delai d'expiration d'une reservation restee EN_ATTENTE
 *
 * `assertBookable()` applique le principe fail-fast : la premiere regle violee
 * leve son exception metier dediee. On ne renvoie pas une liste d'erreurs ici
 * car c'est un invariant de domaine, pas une validation de formulaire (ca,
 * c'est le role de l'adapter HTTP).
 */
public final class BookingConstraints {

    private final int minDurationMinutes;
    private final int maxDurationMinutes;
    private final int maxDaysAhead;
    private final int pendingExpirationMinutes;

    private BookingConstraints(int minDurationMinutes, int maxDurationMinutes, int maxDaysAhead,
            int pendingExpirationMinutes) {
        this.minDurationMinutes = minDurationMinutes;
        this.maxDurationMinutes = maxDurationMinutes;
        this.maxDaysAhead = maxDaysAhead;
        this.pendingExpirationMinutes = pendingExpirationMinutes;
    }

    public static BookingConstraints create(int minDurationMinutes, int maxDurationMinutes, int maxDaysAhead,
            int pendingExpirationMinutes) {
        return new BookingConstraints(minDurationMinutes, maxDurationMinutes, maxDaysAhead, pendingExpirationMinutes);
    }

    /**
     * Valeurs par defaut du POC : 15 min a 8h, 30 jours a l'avance,
     * expiration des reservations non confirmees au bout de 15 min.
     */
    public static BookingConstraints defaults() {
        return new BookingConstraints(15, 8 * 60, 30, 15);
    }

    public int minDurationMinutes() {
        return minDurationMinutes;
    }

    public int maxDurationMinutes() {
        return maxDurationMinutes;
    }

    public int maxDaysAhead() {
        return maxDaysAhead;
    }

    public int pendingExpirationMinutes() {
        return pendingExpirationMinutes;
    }

    public void assertBookable(TimeSlot slot, OffsetDateTime now) {
        if (slot.isInPast(now)) {
            throw BookingInThePastException.forSlot(slot, now);
        }

        OffsetDateTime latestStart = now.plusDays(maxDaysAhead);
        if (slot.start().isAfter(latestStart)) {
            throw BookingTooFarInAdvanceException.forSlot(slot, maxDaysAhead);
        }

        long duration = slot.durationInMinutes();
        if (duration < minDurationMinutes) {
            throw InvalidBookingDurationException.tooShort(duration, minDurationMinutes);
        }
        if (duration > maxDurationMinutes) {
            throw InvalidBookingDurationException.tooLong(duration, maxDurationMinutes);
        }
    }
}
