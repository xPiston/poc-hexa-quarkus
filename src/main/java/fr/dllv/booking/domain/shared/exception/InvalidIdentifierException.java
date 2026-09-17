package fr.dllv.booking.domain.shared.exception;

public final class InvalidIdentifierException extends DomainException {

    private InvalidIdentifierException(String message) {
        super(message);
    }

    public static InvalidIdentifierException forValue(Class<?> type, String value) {
        return new InvalidIdentifierException(
                "La valeur \"%s\" n'est pas un identifiant %s valide (UUID v4 attendu)."
                        .formatted(value, type.getSimpleName()));
    }
}
