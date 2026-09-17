package fr.dllv.booking.infrastructure.notification;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.out.Notifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Adapter sortant : Notifier qui ENREGISTRE les notifications au lieu de les
 * envoyer. Sert de "fake" pour les tests d'application (on assert que la bonne
 * notification a ete emise). Non enregistre comme bean CDI : instancie a la
 * main dans les tests, comme son homologue PHP.
 */
public final class RecordingNotifier implements Notifier {

    private final List<String> reminders = new ArrayList<>();
    private final List<String> promotions = new ArrayList<>();

    @Override
    public void remindUpcoming(Booking booking) {
        reminders.add(booking.id().toString());
    }

    @Override
    public void notifyWaitlistPromotion(Booking booking) {
        promotions.add(booking.id().toString());
    }

    public List<String> reminders() {
        return Collections.unmodifiableList(reminders);
    }

    public List<String> promotions() {
        return Collections.unmodifiableList(promotions);
    }
}
