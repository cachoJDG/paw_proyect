package ar.edu.itba.paw.webapp.mappers.exceptions.custom;

import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class SessionNotFoundExceptionMapper extends GenericNotFoundExceptionMapper<SessionNotFoundException> {
    //
}