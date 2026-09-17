package fr.dllv.booking.domain.booking.valueobject;

import java.util.List;

/**
 * Machine a etats de la reservation.
 *
 *   EN_ATTENTE --> CONFIRMEE --> TERMINEE
 *   EN_ATTENTE --> CONFIRMEE --> ANNULEE | ANNULEE_AVEC_PENALITE
 *   EN_ATTENTE --> EXPIREE   (si non confirmee a temps)
 *
 * Les transitions AUTORISEES sont declarees une seule fois, ici. Tout le reste
 * est interdit et leve InvalidBookingTransitionException (voir Booking).
 *
 * Un enum est le support ideal : ferme (impossible d'inventer un statut), value
 * stable pour la persistance, et immuable par construction.
 */
public enum BookingStatus {
    PENDING("EN_ATTENTE"),
    CONFIRMED("CONFIRMEE"),
    COMPLETED("TERMINEE"),
    CANCELLED("ANNULEE"),
    CANCELLED_WITH_PENALTY("ANNULEE_AVEC_PENALITE"),
    EXPIRED("EXPIREE");

    private final String value;

    BookingStatus(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static BookingStatus fromValue(String value) {
        for (BookingStatus status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Statut de reservation inconnu : " + value);
    }

    /**
     * Etats atteignables depuis l'etat courant.
     */
    public List<BookingStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> List.of(CONFIRMED, EXPIRED);
            case CONFIRMED -> List.of(COMPLETED, CANCELLED, CANCELLED_WITH_PENALTY);
            case COMPLETED, CANCELLED, CANCELLED_WITH_PENALTY, EXPIRED -> List.of();
        };
    }

    public boolean canTransitionTo(BookingStatus target) {
        return allowedTransitions().contains(target);
    }

    /**
     * Etat terminal : plus aucune transition possible.
     */
    public boolean isFinal() {
        return allowedTransitions().isEmpty();
    }

    public boolean isCancelled() {
        return this == CANCELLED || this == CANCELLED_WITH_PENALTY;
    }
}
