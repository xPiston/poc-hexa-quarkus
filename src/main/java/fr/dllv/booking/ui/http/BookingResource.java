package fr.dllv.booking.ui.http;

import fr.dllv.booking.application.booking.support.FlexibleDateTime;
import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.in.CancelBooking;
import fr.dllv.booking.domain.booking.port.in.ConfirmBooking;
import fr.dllv.booking.domain.booking.port.in.CreateBooking;
import fr.dllv.booking.domain.booking.port.in.command.CancelBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.ConfirmBookingCommand;
import fr.dllv.booking.domain.booking.port.in.command.CreateBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.CancellationResult;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.infrastructure.security.AuthenticatedUser;
import fr.dllv.booking.ui.http.dto.CancellationResultDto;
import fr.dllv.booking.ui.http.dto.CreateBookingRequest;
import fr.dllv.booking.ui.http.dto.DataEnvelope;
import fr.dllv.booking.ui.http.dto.ErrorResponse;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Adapter entrant HTTP du contexte Reservation.
 *
 * ECRITURES via les PORTS ENTRANTS (interfaces de use case) ; LECTURES via le
 * port BookingRepository (CQRS-lite). Les exceptions metier remontent et sont
 * traduites en HTTP par DomainExceptionMapper. Le meme use case CreateBooking
 * est aussi expose en CLI (voir ui.console) : un coeur, plusieurs adapters
 * entrants.
 */
@Path("/api/bookings")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

    private static final Pattern UUID_V4 = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$",
            Pattern.CASE_INSENSITIVE);

    @Inject
    CreateBooking createBooking;

    @Inject
    ConfirmBooking confirmBooking;

    @Inject
    CancelBooking cancelBooking;

    @Inject
    BookingRepository bookings;

    @Inject
    SecurityIdentity identity;

    @GET
    public Response index() {
        AuthenticatedUser user = (AuthenticatedUser) identity.getPrincipal();
        var result = bookings.forAttendee(AttendeeId.fromString(user.attendeeId())).stream()
                .map(BookingPresenter::booking)
                .toList();

        return Response.ok(new DataEnvelope<>(result)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response store(CreateBookingRequest request) {
        AuthenticatedUser user = (AuthenticatedUser) identity.getPrincipal();

        Response validationError = validate(request);
        if (validationError != null) {
            return validationError;
        }

        var result = createBooking.handle(new CreateBookingCommand(
                request.resourceId(),
                user.attendeeId(),
                request.startsAt(),
                request.endsAt(),
                request.joinWaitlistOrDefault()));

        return bookingResponse(result.bookingId(), 201);
    }

    @POST
    @Path("/{id}/confirm")
    @Transactional
    public Response confirm(@PathParam("id") String id) {
        var result = confirmBooking.handle(new ConfirmBookingCommand(id));

        return bookingResponse(result.bookingId(), 200);
    }

    @POST
    @Path("/{id}/cancel")
    @Transactional
    public Response cancel(@PathParam("id") String id) {
        CancellationResult result = cancelBooking.handle(new CancelBookingCommand(id));

        return Response.ok(new CancellationResultDto(
                result.bookingId(),
                result.status(),
                result.penaltyApplied(),
                result.promotedBookingId())).build();
    }

    /**
     * Validation TECHNIQUE uniquement (presence, format, coherence). Les regles
     * METIER (passe, duree, disponibilite) restent dans le domaine.
     */
    private Response validate(CreateBookingRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        String resourceId = request.resourceId() == null ? "" : request.resourceId();
        if (!UUID_V4.matcher(resourceId).matches()) {
            errors.put("resource_id", "UUID de ressource requis.");
        }

        OffsetDateTime start = parseDate(request.startsAt());
        OffsetDateTime end = parseDate(request.endsAt());
        if (start == null) {
            errors.put("starts_at", "Date de debut invalide.");
        }
        if (end == null) {
            errors.put("ends_at", "Date de fin invalide.");
        }
        if (start != null && end != null && !end.isAfter(start)) {
            errors.put("ends_at", "La fin doit etre posterieure au debut.");
        }

        return errors.isEmpty() ? null : Response.status(422).entity(ErrorResponse.validation(errors)).build();
    }

    private OffsetDateTime parseDate(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return FlexibleDateTime.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private Response bookingResponse(String bookingId, int status) {
        Booking booking = bookings.ofId(BookingId.fromString(bookingId)).orElseThrow();

        return Response.status(status).entity(new DataEnvelope<>(BookingPresenter.booking(booking))).build();
    }
}
