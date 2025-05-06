package ar.edu.itba.paw.webapp.form.annotations;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.user.PasswordForm;
import ar.edu.itba.paw.webapp.form.user.UserForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {

    @Override
    public void initialize(PasswordMatches constraintAnnotation) {
    }
    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context){
        if(obj instanceof UserForm user){
            return user.getPassword() != null && user.getPassword().equals(user.getRepeatPassword());
        }
        else if(obj instanceof PasswordForm user){
            return user.getPassword() != null && user.getPassword().equals(user.getRepeatPassword());
        }
        return false;

    }
}