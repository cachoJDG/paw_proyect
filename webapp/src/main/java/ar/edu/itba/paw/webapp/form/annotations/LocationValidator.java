package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.models.Location;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class LocationValidator implements ConstraintValidator<LocationConstraint, String> {

    private Set<String> validLocations;

    @Override
    public void initialize(LocationConstraint constraintAnnotation) {
        validLocations = Arrays.stream(Location.values())
                .map(location -> location.getDisplayName().trim().toLowerCase())
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        String normalizedValue = value.trim().toLowerCase();
        return validLocations.contains(normalizedValue);
    }
}