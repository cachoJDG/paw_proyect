package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.ws.rs.NotAllowedException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

@Provider
@Component
public class MethodNotAllowedMapper implements ExceptionMapper<NotAllowedException> {

    @Autowired
    private MessageSource messageSource;


    @Override
    public Response toResponse(NotAllowedException exception) {
        final Locale currentLocale = LocaleContextHolder.getLocale();
        String clientMessage = messageSource.getMessage(exception.getMessage(), null, currentLocale);

        ErrorDto errorDto = new ErrorDto(clientMessage);
        return Response.status(Response.Status.METHOD_NOT_ALLOWED)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}