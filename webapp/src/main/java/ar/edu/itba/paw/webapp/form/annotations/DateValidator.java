package ar.edu.itba.paw.webapp.form.annotations;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class DateValidator implements ConstraintValidator<ValidDate, String> {

    private String pattern;
    // Definimos un año mínimo lógico para tu negocio
    private static final int MIN_YEAR = 0;

    @Override
    public void initialize(ValidDate constraintAnnotation) {
        this.pattern = constraintAnnotation.pattern();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(this.pattern)
                    .withResolverStyle(ResolverStyle.STRICT);

            LocalDate date = LocalDate.parse(value, formatter);

            return date.getYear() >= MIN_YEAR;

        } catch (Exception e) {
            return false;
        }
    }
}