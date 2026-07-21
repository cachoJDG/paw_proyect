package ar.edu.itba.paw.webapp.form.annotations;


import org.glassfish.jersey.media.multipart.FormDataBodyPart;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ValidImageValidatorConstraint implements ConstraintValidator<ValidImage, FormDataBodyPart> {

    @Override
    public void initialize(ValidImage validImage) {

    }
    @Override
    public boolean isValid(FormDataBodyPart formDataBodyPart, ConstraintValidatorContext context) {
        if (formDataBodyPart == null || formDataBodyPart.getMediaType() == null) {
            return false;
        }
        if (!formDataBodyPart.getMediaType().toString().startsWith("image/")) {
            return false;
        }
        try {
            byte[] bytes = formDataBodyPart.getEntityAs(byte[].class);
            if (bytes == null || bytes.length == 0) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }

        return true;
    }
}