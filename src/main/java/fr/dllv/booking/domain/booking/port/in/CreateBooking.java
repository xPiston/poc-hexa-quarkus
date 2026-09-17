package fr.dllv.booking.domain.booking.port.in;

import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;

/**
 * Port ENTRANT (driving port) : cas d'usage "creer une reservation".
 *
 * Les adapters primaires (ressource JAX-RS, commande CLI) dependent de CETTE
 * interface, jamais du Handler concret. Le binding interface -> Handler se
 * fait dans la composition root (infrastructure.config). On peut donc
 * remplacer l'implementation sans toucher aux adapters.
 */
public interface CreateBooking {
    BookingResult handle(CreateBookingCommand command);
}
