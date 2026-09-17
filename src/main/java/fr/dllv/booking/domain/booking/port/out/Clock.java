package fr.dllv.booking.domain.booking.port.out;

import java.time.OffsetDateTime;

/**
 * Port sortant : source de temps.
 *
 * On n'appelle JAMAIS `OffsetDateTime.now()` dans le domaine ou les use cases.
 * Le temps est une DEPENDANCE injectee, ce qui rend toute la logique
 * temporelle (expiration, penalite d'annulation, passe/futur) 100%
 * deterministe et testable via une horloge figee (FixedClock).
 *
 * Deux implementations prevues : SystemClock (prod) et FixedClock (tests) ->
 * demonstration de l'interchangeabilite d'un port.
 */
public interface Clock {
    OffsetDateTime now();
}
