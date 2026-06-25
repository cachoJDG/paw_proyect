package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.badrequest.BadRequestException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(BadRequestExceptionMapper.class);

    @Override
    public Response toResponse(BadRequestException exception) {
        // TODO: está bien logguear acá?
        LOGGER.warn("Bad Request - {}: {}", exception.getClass().getSimpleName(), exception.getMessage());

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorDto(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}