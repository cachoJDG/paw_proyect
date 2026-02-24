package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {
    @Override
    public Response toResponse(WebApplicationException exception) {
        ErrorDto error = new ErrorDto(exception.getMessage());
        return Response.status(exception.getResponse().getStatus())
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}