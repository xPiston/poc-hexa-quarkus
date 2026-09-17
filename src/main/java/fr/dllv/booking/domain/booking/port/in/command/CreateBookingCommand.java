package fr.dllv.booking.domain.booking.port.in.command;

/**
 * Message d'entree du use case CreateBooking.
 *
 * Volontairement en SCALAIRES (String/boolean) : c'est un contrat neutre que
 * n'importe quel adapter primaire (controleur HTTP, commande CLI) peut
 * construire sans connaitre les Value Objects du domaine. C'est le Handler qui
 * traduit ces scalaires en VOs et fait respecter les invariants.
 */
public record CreateBookingCommand(
        String resourceId,
        String attendeeId,
        String startsAt,
        String endsAt,
        boolean joinWaitlistIfFull) {

    public CreateBookingCommand(String resourceId, String attendeeId, String startsAt, String endsAt) {
        this(resourceId, attendeeId, startsAt, endsAt, false);
    }
}
