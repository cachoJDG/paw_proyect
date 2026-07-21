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

@Provider
public class JacksonExceptionMapper implements ExceptionMapper<JsonProcessingException> {

    @Override
    public Response toResponse(JsonProcessingException exception) {
        String message = "The request body contains invalid JSON.";

        switch (exception) {
            case InvalidFormatException formatException ->
                    message = "Data type mismatch. Check the types of your JSON values.";
            case UnrecognizedPropertyException unrecognizedPropertyException ->
                    message = "Unknown property in JSON data. Check the payload structure.";
            case JsonParseException jsonParseException ->
                    message = "Malformed JSON syntax. Check for missing quotes or brackets.";
            default -> {
            }
        }

        ValidationErrorDto errorDto = new ValidationErrorDto();
        errorDto.addError("requestBody", message);

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}