package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.badrequest.BadRequestException;
import ar.edu.itba.paw.interfaces.exceptions.forbidden.ForbiddenException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class ForbiddenExceptionMapper implements ExceptionMapper<ForbiddenException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ForbiddenExceptionMapper.class);

    @Override
    public Response toResponse(ForbiddenException exception) {
        // TODO: está bien logguear acá?
        LOGGER.warn("Forbidden - {}: {}", exception.getClass().getSimpleName(), exception.getMessage());

        return Response.status(Response.Status.FORBIDDEN)
                .entity(new ErrorDto(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}