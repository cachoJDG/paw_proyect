package ar.edu.itba.paw.webapp.dto;

import java.util.ArrayList;
import java.util.List;

public class ValidationErrorDto {

    private final List<ErrorDetail> errors = new ArrayList<>();

    public ValidationErrorDto(){}

    public void addError(String field, String message) {
        errors.add(new ErrorDetail(field, message));
    }

    public List<ErrorDetail> getErrors() {
        return errors;
    }

    public record ErrorDetail(String field, String message) {
    }
}
