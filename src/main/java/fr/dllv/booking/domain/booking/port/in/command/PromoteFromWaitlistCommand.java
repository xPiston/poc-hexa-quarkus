package fr.dllv.booking.domain.booking.port.in.command;

/**
 * Demande de promotion de la liste d'attente sur une ressource pour un creneau
 * qui vient de se liberer.
 */
public record PromoteFromWaitlistCommand(String resourceId, String startsAt, String endsAt) {
}
