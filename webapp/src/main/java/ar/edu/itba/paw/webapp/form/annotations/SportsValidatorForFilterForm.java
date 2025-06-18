package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.models.Sports;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class SportsValidatorForFilterForm implements ConstraintValidator<SportCheckForFilterForm, String> {

    private Set<String> validSports;

    @Override
    public void initialize(SportCheckForFilterForm constraintAnnotation) {
        validSports = Arrays.stream(Sports.values())
                .map(Sports::getDisplayName)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        return validSports.contains(value);
    }
}