package ar.edu.itba.paw.webapp.form.annotations;


import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

@Documented
@Constraint(validatedBy = MaxParticipantsValidator.class)
@Target({TYPE,ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxParticipantsCheck {
    String message() default "{maxParticipants.invalid}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

}
