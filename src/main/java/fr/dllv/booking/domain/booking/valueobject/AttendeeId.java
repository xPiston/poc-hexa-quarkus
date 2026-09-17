package fr.dllv.booking.domain.booking.valueobject;

import fr.dllv.booking.domain.shared.valueobject.Identifier;

/**
 * Identifiant de la personne qui reserve (participant).
 * Le domaine ne connait PAS la notion d'"utilisateur" applicatif : il ne
 * manipule qu'un identifiant opaque. Le mapping vers un compte utilisateur
 * est un detail d'infrastructure (voir UserRecord).
 */
public final class AttendeeId extends Identifier {

    private AttendeeId(String value) {
        super(value);
    }

    public static AttendeeId fromString(String value) {
        return new AttendeeId(requireValidUuid(AttendeeId.class, value));
    }

    public static AttendeeId generate() {
        return new AttendeeId(generateUuidV4());
    }
}
