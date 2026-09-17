package fr.dllv.booking.infrastructure.security;

import java.security.Principal;

/**
 * Identite portee par le SecurityIdentity Quarkus une fois le jeton Bearer
 * valide. Concern SECURITE (infrastructure) : le domaine ne connait qu'un
 * AttendeeId opaque, jamais cette classe.
 */
public record AuthenticatedUser(String id, String attendeeId, String email, String name) implements Principal {

    @Override
    public String getName() {
        return email;
    }
}
