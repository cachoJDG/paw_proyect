package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.notfound.NotFoundException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

@Provider
@Component
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotFoundExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Override
    public Response toResponse(NotFoundException exception) {
        // TODO: está bien logguear acá?
        final Locale currentLocale = LocaleContextHolder.getLocale();
        String logMessage = messageSource.getMessage(exception.getMessage(), null, Locale.ENGLISH);

        LOGGER.warn("Not Found - {}: {}", exception.getClass().getSimpleName(), logMessage);

        String clientMessage = messageSource.getMessage(exception.getMessage(), null, currentLocale);


        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorDto(clientMessage))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}