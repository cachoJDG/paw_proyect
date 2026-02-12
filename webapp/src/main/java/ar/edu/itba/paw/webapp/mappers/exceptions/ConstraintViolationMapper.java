package ar.edu.itba.paw.webapp.mappers.exceptions;

import ar.edu.itba.paw.webapp.dto.ValidationErrorDto;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Iterator;

@Provider
public class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        ValidationErrorDto dto = new ValidationErrorDto();

        // Las violations llegan con algo de la pinta "createSessionForm.location"
        // así que se extrae el último segmento para mostrar solo "location" en el error
        for (ConstraintViolation<?> violation : exception.getConstraintViolations()) {
            String fieldName = getLastFieldName(violation.getPropertyPath());
            String message = violation.getMessage();

            //En caso de cuerpo vacío, el fieldName llega con algo como arg0, que no es útil
            //Así que le asigno un nombre genérico para el error
            if (fieldName == null || fieldName.isEmpty() || fieldName.matches("arg\\d+")) {
                fieldName = "requestBody";
            }

            dto.addError(fieldName, message);
        }

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(dto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private String getLastFieldName(Path path) {
        String fieldName = "";
        Iterator<Path.Node> nodes = path.iterator();
        while (nodes.hasNext()) {
            fieldName = nodes.next().getName();
        }
        return fieldName;
    }
}