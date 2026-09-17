package fr.dllv.booking.application.booking.promotefromwaitlist;

import fr.dllv.booking.application.booking.exception.ResourceNotFoundException;
import fr.dllv.booking.application.booking.support.FlexibleDateTime;
import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.port.in.PromoteFromWaitlist;
import fr.dllv.booking.domain.booking.port.in.command.PromoteFromWaitlistCommand;
import fr.dllv.booking.domain.booking.port.in.result.PromotionResult;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.port.out.Notifier;
import fr.dllv.booking.domain.booking.port.out.ResourceRepository;
import fr.dllv.booking.domain.booking.service.WaitlistPromotionService;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;

import java.util.Optional;

/**
 * Use case PromoteFromWaitlist.
 *
 * Orchestre le service de domaine WaitlistPromotionService (qui, lui, est pur
 * et ne fait aucun effet de bord) puis realise les effets de bord techniques :
 * persistance de la reservation promue + notification via le port Notifier.
 *
 * Sert a la fois de use case autonome ET d'etape declenchee par CancelBooking.
 */
public final class PromoteFromWaitlistHandler implements PromoteFromWaitlist {

    private final BookingRepository bookings;
    private final ResourceRepository resources;
    private final WaitlistPromotionService promotion;
    private final Notifier notifier;

    public PromoteFromWaitlistHandler(BookingRepository bookings, ResourceRepository resources,
            WaitlistPromotionService promotion, Notifier notifier) {
        this.bookings = bookings;
        this.resources = resources;
        this.promotion = promotion;
        this.notifier = notifier;
    }

    @Override
    public PromotionResult handle(PromoteFromWaitlistCommand command) {
        ResourceId resourceId = ResourceId.fromString(command.resourceId());
        TimeSlot freedSlot = TimeSlot.create(
                FlexibleDateTime.parse(command.startsAt()),
                FlexibleDateTime.parse(command.endsAt()));

        Resource resource = resources.ofId(resourceId)
                .orElseThrow(() -> ResourceNotFoundException.withId(resourceId));

        Optional<Booking> promoted = promotion.promoteNext(
                resource,
                freedSlot,
                bookings.confirmedForResource(resourceId),
                bookings.waitlistedForResource(resourceId));

        if (promoted.isEmpty()) {
            return new PromotionResult(null);
        }

        Booking booking = promoted.get();
        bookings.save(booking);
        notifier.notifyWaitlistPromotion(booking);

        return new PromotionResult(booking.id().toString());
    }
}
