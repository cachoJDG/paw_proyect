package ar.edu.itba.paw.webapp.mappers.exceptions;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.ext.ExceptionMapper;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

    @Provider
    public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

        private static final Logger LOGGER = LoggerFactory.getLogger(GenericExceptionMapper.class);

        @Override
        public Response toResponse(Throwable exception) {
            LOGGER.error("Excepción no controlada atrapada: ", exception);

            ErrorDto errorResponse = new ErrorDto(
              "Ocurrió un error inesperado en el servidor: " + exception.getMessage()
            );

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(errorResponse)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

