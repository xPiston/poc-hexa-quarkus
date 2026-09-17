package fr.dllv.booking.infrastructure.notification;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.out.Notifier;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;

import java.time.format.DateTimeFormatter;

/**
 * Adapter sortant : notification par email via Quarkus Mailer (visible dans
 * Mailpit en dev). Equivalent Quarkus du MailerNotifier Symfony.
 *
 * Le domaine ne transporte qu'un AttendeeId (opaque) : on derive une adresse
 * de demonstration. Dans un vrai systeme, un port ContactResolver resoudrait
 * l'email a partir de l'AttendeeId.
 */
public final class MailerNotifier implements Notifier {

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Mailer mailer;
    private final String fromAddress;

    public MailerNotifier(Mailer mailer, String fromAddress) {
        this.mailer = mailer;
        this.fromAddress = fromAddress;
    }

    @Override
    public void remindUpcoming(Booking booking) {
        send(
                booking,
                "Rappel : votre creneau approche",
                "Votre reservation %s debute le %s.".formatted(
                        booking.id(), booking.slot().start().format(DISPLAY_FORMAT)));
    }

    @Override
    public void notifyWaitlistPromotion(Booking booking) {
        send(
                booking,
                "Bonne nouvelle : vous etes confirme",
                "Une place s'est liberee : votre reservation %s (creneau du %s) est confirmee.".formatted(
                        booking.id(), booking.slot().start().format(DISPLAY_FORMAT)));
    }

    private void send(Booking booking, String subject, String body) {
        mailer.send(Mail.withText("%s@booking.test".formatted(booking.attendeeId()), subject, body)
                .setFrom(fromAddress));
    }
}
