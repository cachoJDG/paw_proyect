package ar.edu.itba.paw.webapp.form.annotations;


import org.glassfish.jersey.media.multipart.FormDataBodyPart;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ValidImageValidatorConstraint implements ConstraintValidator<ValidImage, FormDataBodyPart> {

    @Override
    public void initialize(ValidImage validImage) {

    }
    @Override
    public boolean isValid(FormDataBodyPart formDataBodyPart, ConstraintValidatorContext constraintValidatorContext) {
        if (formDataBodyPart == null) {
            System.out.printf("FormDataBodyPart is null%n");
        }
        return formDataBodyPart != null && formDataBodyPart.getMediaType().toString().startsWith("image/");
    }
}