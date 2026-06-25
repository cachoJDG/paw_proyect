package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.conflict.ConflictException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
public class ConflictExceptionMapper implements ExceptionMapper<ConflictException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConflictExceptionMapper.class);

    @Override
    public Response toResponse(ConflictException exception) {
        LOGGER.warn("Conflict - {}: {}", exception.getClass().getSimpleName(), exception.getMessage());

        return Response.status(Response.Status.CONFLICT)
                .entity(new ErrorDto(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}