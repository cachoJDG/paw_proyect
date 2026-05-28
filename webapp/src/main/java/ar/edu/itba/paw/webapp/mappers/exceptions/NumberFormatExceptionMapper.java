package ar.edu.itba.paw.webapp.mappers.exceptions;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.lang.NumberFormatException;

@Provider
public class NumberFormatExceptionMapper implements ExceptionMapper<NumberFormatException> {

    @Override
    public Response toResponse(NumberFormatException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .build();
    }
}