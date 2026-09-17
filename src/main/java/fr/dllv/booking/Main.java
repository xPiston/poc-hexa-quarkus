package fr.dllv.booking;

import fr.dllv.booking.ui.console.TopCommand;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import picocli.CommandLine;

/**
 * Point d'entree unique de l'application. Deux modes, comme la meme codebase
 * PHP servie par php-fpm (HTTP) et par le scheduler (CLI) :
 *  - aucun argument -> demarre le serveur HTTP normalement (API REST) ;
 *  - des arguments -> execute la commande CLI correspondante, puis quitte.
 *
 * C'est le pendant du docker-compose Symfony ou "app"/"web" servent l'API et
 * "scheduler" boucle sur `php bin/console booking:expire-pending` : ici, le
 * meme jar joue les deux roles selon les arguments qu'on lui passe.
 */
@QuarkusMain
public class Main implements QuarkusApplication {

    @Inject
    CommandLine.IFactory factory;

    @Inject
    TopCommand topCommand;

    public static void main(String[] args) {
        Quarkus.run(Main.class, args);
    }

    @Override
    public int run(String... args) {
        if (args.length == 0) {
            Quarkus.waitForExit();
            return 0;
        }

        return new CommandLine(topCommand, factory).execute(args);
    }
}
