package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.webapp.form.EditGroupForm;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class MaxParticipantsValidator implements ConstraintValidator <MaxParticipantsCheck , EditGroupForm> {

    @Autowired
    private SessionService sessionService;

    @Override
    public void initialize(MaxParticipantsCheck constraintAnnotation) {
    }

    @Override
    public boolean isValid(EditGroupForm form, ConstraintValidatorContext constraintValidatorContext) {

        if(form == null || form.getSessionID() == null || form.getMaxPlayers() == null){
            return false;
        }
        int current_participants = sessionService.countParticipants(form.getSessionID());

        return current_participants <= form.getMaxPlayers();
    }
}
