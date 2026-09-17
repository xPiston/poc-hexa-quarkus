package fr.dllv.booking.ui.http.exception;

import fr.dllv.booking.application.booking.exception.BookingNotFoundException;
import fr.dllv.booking.ui.http.dto.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class BookingNotFoundExceptionMapper implements ExceptionMapper<BookingNotFoundException> {

    @Override
    public Response toResponse(BookingNotFoundException exception) {
        return Response.status(404)
                .entity(new ErrorResponse("BookingNotFoundException", exception.getMessage()))
                .build();
    }
}
