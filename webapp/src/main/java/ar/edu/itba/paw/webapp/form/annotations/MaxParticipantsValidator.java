package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.webapp.form.EditSessionForm;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class MaxParticipantsValidator implements ConstraintValidator <MaxParticipantsCheck , EditSessionForm> {

    @Autowired
    private SessionService sessionService;

    @Override
    public void initialize(MaxParticipantsCheck constraintAnnotation) {
    }

    @Override
    public boolean isValid(EditSessionForm form, ConstraintValidatorContext constraintValidatorContext) {

        if(form == null || form.getSessionID() == null || form.getMaxPlayers() == null){
            return false;
        }
        int currentParticipants = sessionService.countParticipants(form.getSessionID());

        return currentParticipants <= form.getMaxPlayers();
    }
}
