package fr.dllv.booking.ui.http.exception;

import fr.dllv.booking.domain.booking.exception.BookingInThePastException;
import fr.dllv.booking.domain.booking.exception.BookingTooFarInAdvanceException;
import fr.dllv.booking.domain.booking.exception.CannotCancelBookingException;
import fr.dllv.booking.domain.booking.exception.InvalidBookingDurationException;
import fr.dllv.booking.domain.booking.exception.InvalidBookingTransitionException;
import fr.dllv.booking.domain.booking.exception.InvalidTimeSlotException;
import fr.dllv.booking.domain.booking.exception.NotWaitlistedException;
import fr.dllv.booking.domain.booking.exception.OverlappingBookingException;
import fr.dllv.booking.domain.shared.exception.DomainException;
import fr.dllv.booking.domain.shared.exception.InvalidIdentifierException;
import fr.dllv.booking.ui.http.dto.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Traduit les exceptions METIER en reponses HTTP, en UN SEUL endroit.
 * Equivalent Quarkus du DomainExceptionListener Symfony : le type de
 * l'exception pilote le code (409 conflit, 422 regle de validite).
 */
@Provider
public final class DomainExceptionMapper implements ExceptionMapper<DomainException> {

    private static final Map<Class<? extends DomainException>, Integer> STATUS = Map.of(
            OverlappingBookingException.class, 409,
            InvalidBookingTransitionException.class, 409,
            CannotCancelBookingException.class, 409,
            NotWaitlistedException.class, 409,
            BookingInThePastException.class, 422,
            BookingTooFarInAdvanceException.class, 422,
            InvalidBookingDurationException.class, 422,
            InvalidTimeSlotException.class, 422,
            InvalidIdentifierException.class, 422);

    @Override
    public Response toResponse(DomainException exception) {
        int status = STATUS.getOrDefault(exception.getClass(), 500);

        return Response.status(status)
                .entity(new ErrorResponse(exception.getClass().getSimpleName(), exception.getMessage()))
                .build();
    }
}
