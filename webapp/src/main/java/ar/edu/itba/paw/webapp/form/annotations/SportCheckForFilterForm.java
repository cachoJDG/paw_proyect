package ar.edu.itba.paw.webapp.form.annotations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = SportsValidatorForFilterForm.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SportCheckForFilterForm {
    String message() default "{sessionFilterForm.sport.invalid}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}