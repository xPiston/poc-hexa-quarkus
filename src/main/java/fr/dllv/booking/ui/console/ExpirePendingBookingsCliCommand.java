package fr.dllv.booking.ui.console;

import fr.dllv.booking.domain.booking.port.in.ExpirePendingBookings;
import fr.dllv.booking.domain.booking.port.in.result.ExpirationResult;
import io.quarkus.arc.Unremovable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import picocli.CommandLine.Command;

import java.util.concurrent.Callable;

/**
 * Adapter entrant NON-HTTP : la CLI/scheduler. Elle declenche EXACTEMENT le
 * meme port entrant (ExpirePendingBookings) que le reste de l'application.
 *
 * @Unremovable : cette classe n'est referencee que par la metadata Picocli de
 * TopCommand (un tableau de classes), qu'Arc ne sait pas analyser statiquement
 * -> sans cette annotation, l'elimination des beans inutilises la supprime.
 */
@ApplicationScoped
@Unremovable
@Command(name = "booking:expire-pending",
        description = "Expire les reservations restees EN_ATTENTE au-dela du delai configure.")
public class ExpirePendingBookingsCliCommand implements Callable<Integer> {

    @Inject
    ExpirePendingBookings useCase;

    @Override
    @Transactional
    public Integer call() {
        ExpirationResult result = useCase.handle();
        System.out.printf("%d reservation(s) expiree(s).%n", result.expiredCount());
        return 0;
    }
}
