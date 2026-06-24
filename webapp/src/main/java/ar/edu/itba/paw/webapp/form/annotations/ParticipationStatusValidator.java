package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.models.session.ParticipationStatus;

import javax.validation.ConstraintValidator;
import java.util.Set;
import javax.validation.ConstraintValidatorContext;


public class ParticipationStatusValidator implements ConstraintValidator<ParticipationStatusConstraint, ParticipationStatus> {

    private Set<String> validStatuses;
    @Override
    public void initialize(ParticipationStatusConstraint constraintAnnotation) {
        validStatuses = Set.of(
            ParticipationStatus.ACCEPTED.name(),
            ParticipationStatus.PENDING.name(),
            ParticipationStatus.REJECTED.name(),
            ParticipationStatus.INVITED.name()
        );
    }

    @Override
    public boolean isValid(ParticipationStatus value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return validStatuses.contains(value.name());
    }
}
