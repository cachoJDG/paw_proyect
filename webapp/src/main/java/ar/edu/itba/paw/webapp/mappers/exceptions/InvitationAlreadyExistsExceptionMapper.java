package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.InvitationAlreadyExists;
import ar.edu.itba.paw.interfaces.exceptions.RequestAlreadyExistsException;
import ar.edu.itba.paw.interfaces.exceptions.UserAlreadyInSessionException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class InvitationAlreadyExistsExceptionMapper implements ExceptionMapper<InvitationAlreadyExists> {

    @Override
    public Response toResponse(InvitationAlreadyExists exception) {
        ErrorDto errorDto = new ErrorDto(exception.getMessage());

        return Response.status(Response.Status.CONFLICT)
                .entity(errorDto)
                .build();
    }
}