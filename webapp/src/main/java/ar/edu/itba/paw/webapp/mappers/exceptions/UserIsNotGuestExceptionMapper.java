package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.UserIsNotGuestException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class UserIsNotGuestExceptionMapper implements ExceptionMapper<UserIsNotGuestException> {

    @Override
    public Response toResponse(UserIsNotGuestException exception) {
        ErrorDto errorDto = new ErrorDto(exception.getMessage());

        return Response.status(Response.Status.CONFLICT)
                .entity(errorDto)
                .build();
    }
}
