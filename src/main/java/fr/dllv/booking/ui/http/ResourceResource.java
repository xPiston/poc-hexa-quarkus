package fr.dllv.booking.ui.http;

import fr.dllv.booking.application.booking.support.FlexibleDateTime;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.port.out.ResourceRepository;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.ui.http.dto.DataEnvelope;
import fr.dllv.booking.ui.http.dto.ErrorResponse;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Adapter entrant HTTP - lecture des ressources et de leur planning.
 * Cote LECTURE, on interroge directement les ports de repository
 * (CQRS-lite), comme dans la version Symfony.
 */
@Path("/api/resources")
@Produces(MediaType.APPLICATION_JSON)
public class ResourceResource {

    @Inject
    ResourceRepository resources;

    @Inject
    BookingRepository bookings;

    @GET
    public Response index() {
        var result = resources.all().stream().map(BookingPresenter::resource).toList();

        return Response.ok(new DataEnvelope<>(result)).build();
    }

    @GET
    @Path("/{resourceId}/schedule")
    @Authenticated
    public Response schedule(@PathParam("resourceId") String resourceId, @QueryParam("from") String from,
            @QueryParam("to") String to) {
        if (from == null || from.isEmpty() || to == null || to.isEmpty()) {
            return Response.status(422)
                    .entity(new ErrorResponse("ValidationError", "Parametres from/to requis."))
                    .build();
        }

        TimeSlot window = TimeSlot.create(FlexibleDateTime.parse(from), FlexibleDateTime.parse(to));
        var result = bookings.overlapping(ResourceId.fromString(resourceId), window).stream()
                .map(BookingPresenter::booking)
                .toList();

        return Response.ok(new DataEnvelope<>(result)).build();
    }
}
