package ar.edu.itba.paw.webapp.mappers.exceptions.custom;

import ar.edu.itba.paw.interfaces.exceptions.SessionRequestNotExistsException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class SessionRequestNotExistsExceptionMapper extends GenericNotFoundExceptionMapper<SessionRequestNotExistsException>{
    //
}
