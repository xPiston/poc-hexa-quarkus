package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.domain.shared.exception.DomainException;

import java.time.format.DateTimeFormatter;

/**
 * Levee quand la ressource n'a plus de capacite disponible sur le creneau
 * demande (chevauchement avec des reservations confirmees au-dela de la
 * capacite). C'est le signal qui declenche la proposition de LISTE D'ATTENTE
 * cote application.
 */
public final class OverlappingBookingException extends DomainException {

    private OverlappingBookingException(String message) {
        super(message);
    }

    public static OverlappingBookingException on(ResourceId resourceId, TimeSlot slot) {
        return new OverlappingBookingException(
                "La ressource %s est complete sur le creneau %s -> %s.".formatted(
                        resourceId,
                        slot.start().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                        slot.end().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)));
    }
}
