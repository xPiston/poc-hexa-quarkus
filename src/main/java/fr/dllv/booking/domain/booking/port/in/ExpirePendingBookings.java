package fr.dllv.booking.domain.booking.port.in;

import fr.dllv.booking.domain.booking.port.in.result.ExpirationResult;

/**
 * Port entrant declenche par un adapter secondaire non-HTTP : le SCHEDULER
 * (commande CLI booking:expire-pending). Meme use case, adapter different :
 * c'est la demonstration "un use case, plusieurs adapters entrants".
 */
public interface ExpirePendingBookings {
    ExpirationResult handle();
}
