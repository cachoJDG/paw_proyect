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

    public static class ErrorDetail {
        private final String field;
        private final String message;

        public ErrorDetail(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public String getField() {
            return field;
        }

        public String getMessage() {
            return message;
        }
    }
}
