package fr.dllv.booking.infrastructure.clock;

import fr.dllv.booking.domain.booking.port.out.Clock;

import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * Adapter sortant : horloge FIGEE (et avancable), pour des tests deterministes.
 *
 * C'est la seconde implementation du port Clock (avec SystemClock cote prod).
 * Grace a elle, on teste l'expiration, les penalites d'annulation, le passe/
 * futur... sans jamais dependre de l'heure reelle.
 *
 * Non enregistree comme bean CDI (comme son homologue PHP) : elle est
 * instanciee a la main dans les tests.
 */
public final class FixedClock implements Clock {

    private OffsetDateTime now;

    public FixedClock(OffsetDateTime now) {
        this.now = now;
    }

    @Override
    public OffsetDateTime now() {
        return now;
    }

    public void setTo(OffsetDateTime now) {
        this.now = now;
    }

    public void advance(Duration interval) {
        this.now = this.now.plus(interval);
    }
}
