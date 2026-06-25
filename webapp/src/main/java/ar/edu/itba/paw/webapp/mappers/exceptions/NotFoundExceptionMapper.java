package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.notfound.NotFoundException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotFoundExceptionMapper.class);

    @Override
    public Response toResponse(NotFoundException exception) {
        // TODO: está bien logguear acá?
        LOGGER.warn("Bad Request - {}: {}", exception.getClass().getSimpleName(), exception.getMessage());

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorDto(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}