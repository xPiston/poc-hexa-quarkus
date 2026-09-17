package fr.dllv.booking.ui.http;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.ui.http.dto.BookingDto;
import fr.dllv.booking.ui.http.dto.ResourceDto;

/**
 * Transforme les entites de domaine en representation JSON (equivalent des
 * API Resources Laravel / Symfony). La couche de presentation ne fait que
 * LIRE le domaine.
 */
public final class BookingPresenter {

    private BookingPresenter() {
    }

    public static BookingDto booking(Booking booking) {
        return new BookingDto(
                booking.id().toString(),
                booking.resourceId().toString(),
                booking.attendeeId().toString(),
                booking.status().value(),
                booking.isWaitlisted(),
                booking.slot().start(),
                booking.slot().end(),
                booking.requestedAt());
    }

    public static ResourceDto resource(Resource resource) {
        return new ResourceDto(resource.id().toString(), resource.name(), resource.capacity());
    }
}
