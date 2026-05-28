package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.NotAllowedException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class MethodNotAllowedMapper implements ExceptionMapper<NotAllowedException> {

    @Override
    public Response toResponse(NotAllowedException exception) {
        // 1. Armamos el DTO de error para mantener consistencia
        ErrorDto errorDto = new ErrorDto("Method Not Allowed");
        return Response.status(Response.Status.METHOD_NOT_ALLOWED)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}