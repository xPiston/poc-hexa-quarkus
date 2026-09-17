package fr.dllv.booking.infrastructure.clock;

import fr.dllv.booking.domain.booking.port.out.Clock;

import java.time.OffsetDateTime;

/**
 * Adapter sortant : horloge systeme reelle (production).
 * Seconde implementation du port Clock, aux cotes de FixedClock (tests).
 */
public final class SystemClock implements Clock {

    @Override
    public OffsetDateTime now() {
        return OffsetDateTime.now();
    }
}
