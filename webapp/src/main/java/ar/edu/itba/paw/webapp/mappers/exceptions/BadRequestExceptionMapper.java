package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.interfaces.exceptions.badrequest.BadRequestException;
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
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {

    private static final Logger LOGGER = LoggerFactory.getLogger(BadRequestExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Override
    public Response toResponse(BadRequestException exception) {

        final Locale currentLocale = LocaleContextHolder.getLocale();

        String logMessage = messageSource.getMessage(exception.getMessage(), null, Locale.ENGLISH);
        LOGGER.warn("Bad Request - {}: {}", exception.getClass().getSimpleName(), logMessage);

        String clientMessage = messageSource.getMessage(exception.getMessage(), null, currentLocale);

        return Response
                .status(Response.Status.BAD_REQUEST)
                .entity(new ErrorDto(clientMessage))
                .build();
    }
}