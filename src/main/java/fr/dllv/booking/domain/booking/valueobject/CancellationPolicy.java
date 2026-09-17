package fr.dllv.booking.domain.booking.valueobject;

import java.time.OffsetDateTime;

/**
 * Politique d'annulation : au-dela du seuil, annulation libre ; en-deca,
 * annulation AVEC PENALITE.
 *
 * On encapsule la regle "24h" dans un Value Object configurable plutot que de
 * la coder en dur, pour deux raisons :
 *  - Reutilisabilite : un cabinet medical voudra 48h, un pret de materiel 2h.
 *  - Testabilite : on injecte une politique deterministe dans les tests.
 */
public final class CancellationPolicy {

    private final int penaltyThresholdMinutes;

    private CancellationPolicy(int penaltyThresholdMinutes) {
        this.penaltyThresholdMinutes = penaltyThresholdMinutes;
    }

    public static CancellationPolicy withThresholdHours(int hours) {
        return new CancellationPolicy(hours * 60);
    }

    /**
     * Politique par defaut du POC : penalite si annulation a moins de 24h.
     */
    public static CancellationPolicy defaults() {
        return withThresholdHours(24);
    }

    public int penaltyThresholdMinutes() {
        return penaltyThresholdMinutes;
    }

    /**
     * Une penalite s'applique si le creneau debute dans MOINS que le seuil.
     */
    public boolean appliesPenalty(TimeSlot slot, OffsetDateTime now) {
        return slot.minutesUntilStart(now) < penaltyThresholdMinutes;
    }
}
