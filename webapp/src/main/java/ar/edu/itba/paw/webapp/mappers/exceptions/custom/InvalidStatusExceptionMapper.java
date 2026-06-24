package ar.edu.itba.paw.webapp.mappers.exceptions.custom;

import ar.edu.itba.paw.interfaces.exceptions.InvalidStatusException;
import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;

import javax.ws.rs.ext.Provider;

@Provider
public class InvalidStatusExceptionMapper extends GenericNotFoundExceptionMapper<InvalidStatusException> {
    //
}