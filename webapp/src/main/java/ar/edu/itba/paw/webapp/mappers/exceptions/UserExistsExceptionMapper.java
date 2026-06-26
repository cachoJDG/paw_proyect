package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.UserExistsException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class UserExistsExceptionMapper implements ExceptionMapper<UserExistsException> {

    @Override
    public Response toResponse(UserExistsException exception) {
        ErrorDto errorDto = new ErrorDto(exception.getMessage());

        return Response.status(Response.Status.CONFLICT)
                .entity(errorDto)
                .build();
    }
}
