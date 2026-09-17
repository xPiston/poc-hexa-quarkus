package fr.dllv.booking.ui.console;

import jakarta.enterprise.context.ApplicationScoped;
import picocli.CommandLine.Command;

/**
 * Racine des commandes CLI (adapter entrant "scheduler"). Regroupe les
 * commandes qui declenchent les memes ports entrants que l'API HTTP.
 */
@ApplicationScoped
@Command(name = "booking-app",
        mixinStandardHelpOptions = true,
        subcommands = { CreateBookingCliCommand.class, ExpirePendingBookingsCliCommand.class })
public class TopCommand implements Runnable {

    @Override
    public void run() {
        System.out.println("Utilisez --help pour la liste des commandes disponibles.");
    }
}
