package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.springframework.security.access.AccessDeniedException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class AccessDeniedExceptionMapper implements ExceptionMapper<AccessDeniedException> {

    @Override
    public Response toResponse(AccessDeniedException exception) {
        ErrorDto errorDto = new ErrorDto(exception.getMessage() != null ? exception.getMessage() : "Access Denied");
        return Response
                .status(Response.Status.FORBIDDEN).
                entity(errorDto).
                build();
    }
}