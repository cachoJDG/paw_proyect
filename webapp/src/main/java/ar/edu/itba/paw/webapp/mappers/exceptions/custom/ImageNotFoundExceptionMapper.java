package ar.edu.itba.paw.webapp.mappers.exceptions.custom;

import ar.edu.itba.paw.interfaces.exceptions.ImageNotFoundException;

import javax.ws.rs.ext.Provider;

@Provider
public class ImageNotFoundExceptionMapper extends GenericNotFoundExceptionMapper<ImageNotFoundException> {
     //
}
