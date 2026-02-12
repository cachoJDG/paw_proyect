package ar.edu.itba.paw.webapp.mappers.exceptions;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import ar.edu.itba.paw.webapp.dto.ValidationErrorDto;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

// Mapeador de excepciones de Jackson para manejar errores de deserialización JSON
// Acá no traduzco porque son errores para gente malintencionada, no para el usuario final. El mensaje se traduce en el front,
// y es un mensaje genérico que no da detalles específicos de la excepción.
@Provider
public class JacksonExceptionMapper implements ExceptionMapper<JsonProcessingException> {

    @Override
    public Response toResponse(JsonProcessingException exception) {
        Response.Status status = Response.Status.BAD_REQUEST;
        System.out.println("CLASE DE LA EXCEPCIÓN: " + exception.getClass().getCanonicalName());
        String message = "El JSON enviado es inválido o tiene errores de formato.";

        switch (exception) {
            case InvalidFormatException formatException -> message = "Invalid JSON data.";
            case UnrecognizedPropertyException unrecognizedPropertyException -> message = "Unknown property in JSON data.";
            case JsonParseException jsonParseException -> message = "Invalid value in JSON data.";
            default -> {
                //
            }
        }

        ValidationErrorDto errorDto = new ValidationErrorDto();
        errorDto.addError("json", message);

        return Response.status(status)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}