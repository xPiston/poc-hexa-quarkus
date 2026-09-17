package fr.dllv.booking.domain.booking.service;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Service de domaine : choisit et promeut la prochaine reservation en liste
 * d'attente lorsqu'une place se libere sur une ressource.
 *
 * Politique : "premier arrive, premier servi" -> on trie les demandes en
 * attente par date de demande, et on promeut la premiere qui :
 *   1. chevauche le creneau libere,
 *   2. tient dans la capacite desormais disponible.
 *
 * Le service MUTE l'agregat promu (il appelle promoteFromWaitlist) mais ne
 * declenche AUCUN effet de bord technique (pas de notification, pas de save).
 * La notification et la persistance sont orchestrees par le use case : le
 * domaine reste pur.
 */
public final class WaitlistPromotionService {

    private final SlotAvailabilityChecker availabilityChecker;

    public WaitlistPromotionService(SlotAvailabilityChecker availabilityChecker) {
        this.availabilityChecker = availabilityChecker;
    }

    /**
     * @param confirmedBookings  reservations confirmees restantes sur la ressource
     * @param waitlistedBookings demandes EN_ATTENTE en liste d'attente
     * @return la reservation promue (deja passee en CONFIRMEE), ou empty
     */
    public Optional<Booking> promoteNext(Resource resource, TimeSlot freedSlot, List<Booking> confirmedBookings,
            List<Booking> waitlistedBookings) {
        List<Booking> sorted = waitlistedBookings.stream()
                .sorted(Comparator.comparing(Booking::requestedAt))
                .toList();

        for (Booking candidate : sorted) {
            if (!candidate.slot().overlaps(freedSlot)) {
                continue;
            }

            if (availabilityChecker.isAvailable(resource, candidate.slot(), confirmedBookings)) {
                candidate.promoteFromWaitlist();

                return Optional.of(candidate);
            }
        }

        return Optional.empty();
    }
}
