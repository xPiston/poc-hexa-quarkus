package fr.dllv.booking.domain.booking.port.out;

import fr.dllv.booking.domain.booking.entity.Booking;

/**
 * Port sortant : notification du participant.
 *
 * Le domaine exprime QUOI notifier (rappel de creneau, promotion depuis la
 * liste d'attente), jamais COMMENT (email, SMS, push, log...). Le canal reel
 * est un detail d'infrastructure.
 *
 * Plusieurs implementations dans le POC : MailerNotifier (via Mailpit) et
 * LogNotifier (fake de demo/dev) -> port interchangeable.
 */
public interface Notifier {

    /**
     * Rappel envoye a l'approche du creneau (regle : -1h).
     */
    void remindUpcoming(Booking booking);

    /**
     * Notification de promotion automatique depuis la liste d'attente.
     */
    void notifyWaitlistPromotion(Booking booking);
}
