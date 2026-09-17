package fr.dllv.booking.domain.booking.valueobject;

import fr.dllv.booking.domain.booking.exception.InvalidTimeSlotException;

import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * Creneau horaire : un intervalle [start, end[ immuable.
 *
 * POURQUOI un Value Object et pas deux OffsetDateTime balades ?
 *  - L'invariant "end > start" est garanti a la construction : un TimeSlot
 *    invalide ne peut jamais exister.
 *  - La logique de chevauchement (`overlaps`) vit AVEC la donnee, pas eparpillee
 *    dans des services. C'est le principe "Tell, don't ask".
 *  - Immuable : on ne peut pas muter un creneau apres coup (pas de setter).
 *
 * Convention d'intervalle : demi-ouvert [start, end[. Deux creneaux qui se
 * touchent (10h-11h et 11h-12h) NE se chevauchent PAS.
 */
public final class TimeSlot {

    private final OffsetDateTime start;
    private final OffsetDateTime end;

    private TimeSlot(OffsetDateTime start, OffsetDateTime end) {
        this.start = start;
        this.end = end;
    }

    public static TimeSlot create(OffsetDateTime start, OffsetDateTime end) {
        if (!end.isAfter(start)) {
            throw InvalidTimeSlotException.endBeforeStart(start, end);
        }
        return new TimeSlot(start, end);
    }

    public OffsetDateTime start() {
        return start;
    }

    public OffsetDateTime end() {
        return end;
    }

    public long durationInMinutes() {
        return Duration.between(start, end).toMinutes();
    }

    /**
     * Intervalle demi-ouvert : chevauchement strict.
     * [10,11[ et [11,12[ -> false. [10,11[ et [10:30,11:30[ -> true.
     */
    public boolean overlaps(TimeSlot other) {
        return this.start.isBefore(other.end) && other.start.isBefore(this.end);
    }

    public boolean isInPast(OffsetDateTime now) {
        return this.start.isBefore(now);
    }

    public boolean hasEndedBy(OffsetDateTime now) {
        return !this.end.isAfter(now);
    }

    /**
     * Nombre de minutes entre "maintenant" et le debut du creneau
     * (negatif si le creneau a deja commence).
     */
    public long minutesUntilStart(OffsetDateTime now) {
        return Duration.between(now, start).toMinutes();
    }

    public boolean equals(TimeSlot other) {
        return this.start.isEqual(other.start) && this.end.isEqual(other.end);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TimeSlot slot && equals(slot);
    }

    @Override
    public int hashCode() {
        return start.toInstant().hashCode() * 31 + end.toInstant().hashCode();
    }
}
