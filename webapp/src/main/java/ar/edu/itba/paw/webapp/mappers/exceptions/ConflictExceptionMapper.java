package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.conflict.ConflictException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Provider
@Component
public class ConflictExceptionMapper implements ExceptionMapper<ConflictException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConflictExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Override
    public Response toResponse(ConflictException exception) {

        final Locale currentLocale = LocaleContextHolder.getLocale();

        LOGGER.warn("Conflict - {}: {}", exception.getClass().getSimpleName(), exception.getMessage());

        String clientMessage = messageSource.getMessage(exception.getMessage(), null, currentLocale);

        return Response.status(Response.Status.CONFLICT)
                .entity(new ErrorDto(clientMessage))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}