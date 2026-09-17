package fr.dllv.booking.domain.booking.service;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;

import java.util.List;

/**
 * Service de domaine : decide si un creneau est disponible sur une ressource.
 *
 * POURQUOI un service et pas une methode de l'entite ?
 *  - La disponibilite depend de PLUSIEURS reservations (les autres bookings de
 *    la ressource), pas d'un seul agregat. Cette logique n'appartient donc a
 *    aucune entite en particulier : c'est un "Domain Service" au sens DDD.
 *  - Il reste PUR : on lui passe les reservations existantes (fournies par le
 *    repository cote application), il ne va rien chercher lui-meme.
 *
 * Regle : disponible si le nombre de reservations CONFIRMEES qui chevauchent le
 * creneau est strictement inferieur a la capacite de la ressource.
 */
public final class SlotAvailabilityChecker {

    public boolean isAvailable(Resource resource, TimeSlot slot, List<Booking> existingBookings) {
        return confirmedOverlapCount(slot, existingBookings) < resource.capacity();
    }

    private int confirmedOverlapCount(TimeSlot slot, List<Booking> existingBookings) {
        int count = 0;

        for (Booking booking : existingBookings) {
            if (booking.status() == BookingStatus.CONFIRMED && booking.slot().overlaps(slot)) {
                count++;
            }
        }

        return count;
    }
}
