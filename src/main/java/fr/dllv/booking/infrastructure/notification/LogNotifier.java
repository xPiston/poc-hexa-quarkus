package fr.dllv.booking.infrastructure.notification;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.out.Notifier;
import org.jboss.logging.Logger;

import java.time.format.DateTimeFormatter;

/**
 * Adapter sortant : Notifier qui ECRIT DANS LES LOGS.
 *
 * "Fake" ideal pour la demo/dev : on visualise les notifications dans les
 * logs sans configurer de vrai canal. Selectionne via la propriete
 * `booking.notifier=log`.
 */
public final class LogNotifier implements Notifier {

    private static final Logger LOG = Logger.getLogger(LogNotifier.class);

    @Override
    public void remindUpcoming(Booking booking) {
        LOG.infof("[Booking] Rappel de creneau a venir %s", context(booking));
    }

    @Override
    public void notifyWaitlistPromotion(Booking booking) {
        LOG.infof("[Booking] Promotion depuis la liste d'attente %s", context(booking));
    }

    private String context(Booking booking) {
        return "booking_id=%s attendee_id=%s resource_id=%s starts_at=%s".formatted(
                booking.id(),
                booking.attendeeId(),
                booking.resourceId(),
                booking.slot().start().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
    }
}
