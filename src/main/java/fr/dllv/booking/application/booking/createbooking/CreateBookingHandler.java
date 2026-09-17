package fr.dllv.booking.application.booking.createbooking;

import fr.dllv.booking.application.booking.exception.ResourceNotFoundException;
import fr.dllv.booking.application.booking.support.FlexibleDateTime;
import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.exception.OverlappingBookingException;
import fr.dllv.booking.domain.booking.port.in.CreateBooking;
import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.port.out.Clock;
import fr.dllv.booking.domain.booking.port.out.ResourceRepository;
import fr.dllv.booking.domain.booking.service.SlotAvailabilityChecker;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingConstraints;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Use case CreateBooking.
 *
 * Ce Handler ORCHESTRE le domaine, il ne contient pas de regle metier lui-meme :
 *  - il lit le temps via le port Clock (jamais OffsetDateTime.now()),
 *  - il delegue la validite du creneau a BookingConstraints,
 *  - il delegue la disponibilite a SlotAvailabilityChecker,
 *  - il persiste via le port BookingRepository.
 *
 * Toutes ses dependances sont des INTERFACES (ports) : il est totalement
 * decouple de PostgreSQL, de Quarkus, du canal de notification, etc.
 *
 * Regle de creation : une reservation nait EN_ATTENTE (un "hold"). Elle devra
 * etre confirmee (ConfirmBooking) sous peine d'expiration (ExpirePendingBookings).
 */
public final class CreateBookingHandler implements CreateBooking {

    private final BookingRepository bookings;
    private final ResourceRepository resources;
    private final SlotAvailabilityChecker availability;
    private final Clock clock;
    private final BookingConstraints constraints;

    public CreateBookingHandler(BookingRepository bookings, ResourceRepository resources,
            SlotAvailabilityChecker availability, Clock clock, BookingConstraints constraints) {
        this.bookings = bookings;
        this.resources = resources;
        this.availability = availability;
        this.clock = clock;
        this.constraints = constraints;
    }

    @Override
    public BookingResult handle(CreateBookingCommand command) {
        OffsetDateTime now = clock.now();

        ResourceId resourceId = ResourceId.fromString(command.resourceId());
        AttendeeId attendeeId = AttendeeId.fromString(command.attendeeId());
        TimeSlot slot = TimeSlot.create(
                FlexibleDateTime.parse(command.startsAt()),
                FlexibleDateTime.parse(command.endsAt()));

        Resource resource = resources.ofId(resourceId)
                .orElseThrow(() -> ResourceNotFoundException.withId(resourceId));

        // Invariants de creation (passe, horizon, duree) : peut lever une
        // exception metier dediee, remontee telle quelle a l'adapter.
        constraints.assertBookable(slot, now);

        List<Booking> existing = bookings.overlapping(resourceId, slot);
        boolean isAvailable = availability.isAvailable(resource, slot, existing);

        if (!isAvailable && !command.joinWaitlistIfFull()) {
            throw OverlappingBookingException.on(resourceId, slot);
        }

        Booking booking = Booking.request(
                BookingId.generate(),
                resourceId,
                attendeeId,
                slot,
                now,
                !isAvailable);

        bookings.save(booking);

        return BookingResult.fromBooking(booking);
    }
}
