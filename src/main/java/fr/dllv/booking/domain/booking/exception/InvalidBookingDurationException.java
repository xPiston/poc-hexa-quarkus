package fr.dllv.booking.domain.booking.exception;

import fr.dllv.booking.domain.shared.exception.DomainException;

public final class InvalidBookingDurationException extends DomainException {

    private InvalidBookingDurationException(String message) {
        super(message);
    }

    public static InvalidBookingDurationException tooShort(long actualMinutes, int minMinutes) {
        return new InvalidBookingDurationException(
                "Duree de reservation trop courte : %d min (minimum %d min)."
                        .formatted(actualMinutes, minMinutes));
    }

    public static InvalidBookingDurationException tooLong(long actualMinutes, int maxMinutes) {
        return new InvalidBookingDurationException(
                "Duree de reservation trop longue : %d min (maximum %d min)."
                        .formatted(actualMinutes, maxMinutes));
    }
}
