package fr.dllv.booking.infrastructure.config;

import fr.dllv.booking.application.booking.cancelbooking.CancelBookingHandler;
import fr.dllv.booking.application.booking.confirmbooking.ConfirmBookingHandler;
import fr.dllv.booking.application.booking.createbooking.CreateBookingHandler;
import fr.dllv.booking.application.booking.expirependingbookings.ExpirePendingBookingsHandler;
import fr.dllv.booking.application.booking.promotefromwaitlist.PromoteFromWaitlistHandler;
import fr.dllv.booking.domain.booking.port.in.CancelBooking;
import fr.dllv.booking.domain.booking.port.in.ConfirmBooking;
import fr.dllv.booking.domain.booking.port.in.CreateBooking;
import fr.dllv.booking.domain.booking.port.in.ExpirePendingBookings;
import fr.dllv.booking.domain.booking.port.in.PromoteFromWaitlist;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.port.out.Clock;
import fr.dllv.booking.domain.booking.port.out.Notifier;
import fr.dllv.booking.domain.booking.port.out.ResourceRepository;
import fr.dllv.booking.domain.booking.service.SlotAvailabilityChecker;
import fr.dllv.booking.domain.booking.service.WaitlistPromotionService;
import fr.dllv.booking.domain.booking.valueobject.BookingConstraints;
import fr.dllv.booking.domain.booking.valueobject.CancellationPolicy;
import fr.dllv.booking.infrastructure.clock.SystemClock;
import fr.dllv.booking.infrastructure.notification.LogNotifier;
import fr.dllv.booking.infrastructure.notification.MailerNotifier;
import fr.dllv.booking.infrastructure.persistence.jpa.BookingMapper;
import fr.dllv.booking.infrastructure.persistence.jpa.JpaBookingRepository;
import fr.dllv.booking.infrastructure.persistence.jpa.JpaResourceRepository;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * COMPOSITION ROOT : relie chaque PORT (interface du domaine) a son ADAPTER.
 *
 * C'est le seul endroit qui connait les deux cotes. Changer d'implementation
 * se fait ici, sans toucher au domaine ni aux use cases. Equivalent Quarkus du
 * config/services.yaml de la version Symfony : les entites, Value Objects,
 * exceptions, ports et services de domaine restent de simples classes Java
 * sans la moindre annotation framework, uniquement instanciees ici.
 */
@ApplicationScoped
public class CompositionRoot {

    // --- Value Objects de configuration -------------------------------------

    @Produces
    @ApplicationScoped
    public BookingConstraints bookingConstraints(
            @ConfigProperty(name = "booking.min-duration-minutes", defaultValue = "15") int minDuration,
            @ConfigProperty(name = "booking.max-duration-minutes", defaultValue = "480") int maxDuration,
            @ConfigProperty(name = "booking.max-days-ahead", defaultValue = "30") int maxDaysAhead,
            @ConfigProperty(name = "booking.pending-expiration-minutes", defaultValue = "15") int pendingExpiration) {
        return BookingConstraints.create(minDuration, maxDuration, maxDaysAhead, pendingExpiration);
    }

    @Produces
    @ApplicationScoped
    public CancellationPolicy cancellationPolicy(
            @ConfigProperty(name = "booking.penalty-threshold-hours", defaultValue = "24") int thresholdHours) {
        return CancellationPolicy.withThresholdHours(thresholdHours);
    }

    // --- Services de domaine -------------------------------------------------

    @Produces
    @ApplicationScoped
    public SlotAvailabilityChecker slotAvailabilityChecker() {
        return new SlotAvailabilityChecker();
    }

    @Produces
    @ApplicationScoped
    public WaitlistPromotionService waitlistPromotionService(SlotAvailabilityChecker availability) {
        return new WaitlistPromotionService(availability);
    }

    // --- Ports SORTANTS -> adapters d'infrastructure --------------------------

    @Produces
    @ApplicationScoped
    public BookingMapper bookingMapper() {
        return new BookingMapper();
    }

    @Produces
    @ApplicationScoped
    public BookingRepository bookingRepository(EntityManager em, BookingMapper mapper) {
        return new JpaBookingRepository(em, mapper);
    }

    @Produces
    @ApplicationScoped
    public ResourceRepository resourceRepository(EntityManager em) {
        return new JpaResourceRepository(em);
    }

    @Produces
    @ApplicationScoped
    public Clock clock() {
        return new SystemClock();
    }

    @Produces
    @ApplicationScoped
    public Notifier notifier(Mailer mailer,
            @ConfigProperty(name = "booking.notifier", defaultValue = "mailer") String notifierType,
            @ConfigProperty(name = "booking.mail-from", defaultValue = "no-reply@booking.test") String fromAddress) {
        return "log".equals(notifierType) ? new LogNotifier() : new MailerNotifier(mailer, fromAddress);
    }

    // --- Ports ENTRANTS -> handlers applicatifs -------------------------------

    @Produces
    @ApplicationScoped
    public CreateBooking createBooking(BookingRepository bookings, ResourceRepository resources,
            SlotAvailabilityChecker availability, Clock clock, BookingConstraints constraints) {
        return new CreateBookingHandler(bookings, resources, availability, clock, constraints);
    }

    @Produces
    @ApplicationScoped
    public ConfirmBooking confirmBooking(BookingRepository bookings, ResourceRepository resources,
            SlotAvailabilityChecker availability) {
        return new ConfirmBookingHandler(bookings, resources, availability);
    }

    @Produces
    @ApplicationScoped
    public PromoteFromWaitlist promoteFromWaitlist(BookingRepository bookings, ResourceRepository resources,
            WaitlistPromotionService promotion, Notifier notifier) {
        return new PromoteFromWaitlistHandler(bookings, resources, promotion, notifier);
    }

    @Produces
    @ApplicationScoped
    public CancelBooking cancelBooking(BookingRepository bookings, PromoteFromWaitlist promoteFromWaitlist,
            Clock clock, CancellationPolicy policy) {
        return new CancelBookingHandler(bookings, promoteFromWaitlist, clock, policy);
    }

    @Produces
    @ApplicationScoped
    public ExpirePendingBookings expirePendingBookings(BookingRepository bookings, Clock clock,
            BookingConstraints constraints) {
        return new ExpirePendingBookingsHandler(bookings, clock, constraints);
    }
}
