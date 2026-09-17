package fr.dllv.booking.application.booking;

import fr.dllv.booking.application.booking.cancelbooking.CancelBookingHandler;
import fr.dllv.booking.application.booking.confirmbooking.ConfirmBookingHandler;
import fr.dllv.booking.application.booking.createbooking.CreateBookingHandler;
import fr.dllv.booking.application.booking.expirependingbookings.ExpirePendingBookingsHandler;
import fr.dllv.booking.application.booking.promotefromwaitlist.PromoteFromWaitlistHandler;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.service.SlotAvailabilityChecker;
import fr.dllv.booking.domain.booking.service.WaitlistPromotionService;
import fr.dllv.booking.domain.booking.valueobject.BookingConstraints;
import fr.dllv.booking.domain.booking.valueobject.CancellationPolicy;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.infrastructure.clock.FixedClock;
import fr.dllv.booking.infrastructure.notification.RecordingNotifier;
import fr.dllv.booking.infrastructure.persistence.inmemory.InMemoryBookingRepository;
import fr.dllv.booking.infrastructure.persistence.inmemory.InMemoryResourceRepository;

import static fr.dllv.booking.support.TestDates.at;

/**
 * Cable un "hexagone" complet avec des adapters EN MEMOIRE.
 *
 * C'est exactement ce que fait CompositionRoot cote infrastructure, mais a la
 * main et sans CDI : la meme couche Application fonctionne a l'identique, ce
 * qui demontre son independance vis-a-vis de l'infrastructure et du framework.
 */
public final class BookingScenario {

    public final InMemoryBookingRepository bookings = new InMemoryBookingRepository();
    public final InMemoryResourceRepository resources = new InMemoryResourceRepository();
    public final FixedClock clock;
    public final RecordingNotifier notifier = new RecordingNotifier();
    public final BookingConstraints constraints = BookingConstraints.defaults();
    public final CancellationPolicy policy = CancellationPolicy.defaults();

    public final CreateBookingHandler create;
    public final ConfirmBookingHandler confirm;
    public final CancelBookingHandler cancel;
    public final PromoteFromWaitlistHandler promote;
    public final ExpirePendingBookingsHandler expire;

    public BookingScenario() {
        this("2026-07-03 09:00");
    }

    public BookingScenario(String now) {
        this.clock = new FixedClock(at(now));

        SlotAvailabilityChecker availability = new SlotAvailabilityChecker();
        WaitlistPromotionService promotionService = new WaitlistPromotionService(availability);

        this.create = new CreateBookingHandler(bookings, resources, availability, clock, constraints);
        this.confirm = new ConfirmBookingHandler(bookings, resources, availability);
        this.promote = new PromoteFromWaitlistHandler(bookings, resources, promotionService, notifier);
        this.cancel = new CancelBookingHandler(bookings, promote, clock, policy);
        this.expire = new ExpirePendingBookingsHandler(bookings, clock, constraints);
    }

    public ResourceId withResource() {
        return withResource("Salle Everest", 1);
    }

    public ResourceId withResource(int capacity) {
        return withResource("Salle Everest", capacity);
    }

    public ResourceId withResource(String name, int capacity) {
        ResourceId id = ResourceId.generate();
        resources.add(Resource.create(id, name, capacity));
        return id;
    }
}
