package fr.dllv.booking.ui.console;

import fr.dllv.booking.domain.booking.port.in.CreateBooking;
import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;
import fr.dllv.booking.domain.shared.exception.DomainException;
import io.quarkus.arc.Unremovable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.concurrent.Callable;

/**
 * SECOND adapter entrant pour le MEME use case que le POST /api/bookings.
 * Preuve directe : "un use case, deux adapters entrants" (HTTP + CLI).
 *
 * @Unremovable : voir ExpirePendingBookingsCliCommand.
 */
@ApplicationScoped
@Unremovable
@Command(name = "booking:create", description = "Cree une reservation via le use case CreateBooking (adapter CLI).")
public class CreateBookingCliCommand implements Callable<Integer> {

    @Inject
    CreateBooking useCase;

    @Parameters(index = "0", description = "UUID de la ressource")
    String resource;

    @Parameters(index = "1", description = "UUID du participant")
    String attendee;

    @Parameters(index = "2", description = "Debut ISO 8601 (ex: 2026-07-10T10:00:00Z)")
    String start;

    @Parameters(index = "3", description = "Fin ISO 8601")
    String end;

    @Option(names = "--waitlist", description = "S'inscrire en liste d'attente si complet")
    boolean waitlist;

    @Override
    @Transactional
    public Integer call() {
        try {
            BookingResult result = useCase.handle(new CreateBookingCommand(resource, attendee, start, end, waitlist));
            System.out.printf(
                    "Reservation %s creee (statut %s%s).%n",
                    result.bookingId(),
                    result.status(),
                    result.waitlisted() ? ", liste d'attente" : "");
            return 0;
        } catch (DomainException e) {
            System.err.println(e.getMessage());
            return 1;
        }
    }
}
