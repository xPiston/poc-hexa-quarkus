package fr.dllv.booking.ui.http.exception;

import fr.dllv.booking.application.booking.exception.ResourceNotFoundException;
import fr.dllv.booking.ui.http.dto.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public final class ResourceNotFoundExceptionMapper implements ExceptionMapper<ResourceNotFoundException> {

    @Override
    public Response toResponse(ResourceNotFoundException exception) {
        return Response.status(404)
                .entity(new ErrorResponse("ResourceNotFoundException", exception.getMessage()))
                .build();
    }
}
