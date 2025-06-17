package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.models.Location;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class LocationValidatorForFilterForm implements ConstraintValidator<LocationConstraintForFilterForm, String> {

    private Set<String> validLocations;

    @Override
    public void initialize(LocationConstraintForFilterForm constraintAnnotation) {
        validLocations = Arrays.stream(Location.values())
                .map(Location::getDisplayName)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        return validLocations.contains(value);
    }
}