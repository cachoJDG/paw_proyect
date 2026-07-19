package ar.edu.itba.paw.webapp.mappers.exceptions;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.lang.NumberFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
public class NumberFormatExceptionMapper implements ExceptionMapper<NumberFormatException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumberFormatExceptionMapper.class);

    @Override
    public Response toResponse(NumberFormatException exception) {
        LOGGER.error("Number format exception occurred: {}", exception.getMessage());
        return Response.status(Response.Status.NOT_FOUND)
                .build();
    }
}