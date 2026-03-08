package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.models.Language;
import ar.edu.itba.paw.models.Location;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class LanguageValidator implements ConstraintValidator<LanguageConstraint, String> {

    private Set<String> validLanguages;

    @Override
    public void initialize(LanguageConstraint constraintAnnotation) {
        validLanguages = Arrays.stream(Language.values())
                .map(Language::getLanguageCode)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        return validLanguages.contains(value);
    }
}