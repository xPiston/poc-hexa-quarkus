package fr.dllv.booking.domain.shared.valueobject;

import fr.dllv.booking.domain.shared.exception.InvalidIdentifierException;

import java.security.SecureRandom;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Base immuable pour tous les identifiants types du domaine.
 *
 * POURQUOI un Value Object plutot qu'un simple String ?
 *  - Type-safety : une methode qui attend un BookingId ne peut PAS recevoir
 *    un ResourceId par erreur, meme si les deux sont des UUID. Le compilateur
 *    attrape la faute avant l'execution.
 *  - Validation centralisee : un identifiant invalide ne peut jamais exister
 *    en memoire (fail-fast a la construction).
 *  - Intention : `Booking.request(BookingId id, ...)` se lit tout seul.
 *
 * Java n'a pas d'equivalent de `new static()` : chaque sous-classe finale
 * (BookingId, ResourceId, AttendeeId) expose donc ses propres factories
 * `fromString` / `generate`, qui s'appuient sur les helpers `protected` d'ici.
 * La generation d'UUID v4 est faite en Java natif (SecureRandom), pour garder
 * le domaine litteralement SANS aucune dependance tierce.
 */
public abstract class Identifier {

    private static final Pattern UUID_V4 = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$",
            Pattern.CASE_INSENSITIVE);

    private static final SecureRandom RANDOM = new SecureRandom();

    private final String value;

    protected Identifier(String value) {
        this.value = value;
    }

    protected static String requireValidUuid(Class<? extends Identifier> type, String rawValue) {
        String value = rawValue == null ? "" : rawValue.trim();
        if (!isValidUuid(value)) {
            throw InvalidIdentifierException.forValue(type, value);
        }
        return value;
    }

    protected static String generateUuidV4() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        bytes[6] = (byte) ((bytes[6] & 0x0f) | 0x40); // version 4
        bytes[8] = (byte) ((bytes[8] & 0x3f) | 0x80); // variant RFC 4122

        StringBuilder hex = new StringBuilder(32);
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }

        return hex.substring(0, 8) + "-" + hex.substring(8, 12) + "-" + hex.substring(12, 16) + "-"
                + hex.substring(16, 20) + "-" + hex.substring(20, 32);
    }

    private static boolean isValidUuid(String value) {
        return !value.isEmpty() && UUID_V4.matcher(value).matches();
    }

    @Override
    public final String toString() {
        return value;
    }

    /**
     * Egalite STRUCTURELLE : meme type concret ET meme valeur.
     * Deux Value Objects sont interchangeables s'ils sont egaux.
     */
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return value.equals(((Identifier) other).value);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), value);
    }
}
