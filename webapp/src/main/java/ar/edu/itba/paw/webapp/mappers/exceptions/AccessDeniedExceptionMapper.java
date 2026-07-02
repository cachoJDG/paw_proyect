package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

@Provider
@Component
public class AccessDeniedExceptionMapper implements ExceptionMapper<AccessDeniedException> {

    @Autowired
    private MessageSource messageSource;

    @Override
    public Response toResponse(AccessDeniedException exception) {

        final Locale currentLocale = LocaleContextHolder.getLocale();
        String clientMessage = messageSource.getMessage(exception.getMessage(), null, currentLocale);

        ErrorDto errorDto = new ErrorDto(clientMessage);
        return Response
                .status(Response.Status.FORBIDDEN)
                .entity(errorDto)
                .build();
    }
}