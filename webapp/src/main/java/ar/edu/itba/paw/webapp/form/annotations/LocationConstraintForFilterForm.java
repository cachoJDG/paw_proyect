package ar.edu.itba.paw.webapp.form.annotations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LocationValidatorForFilterForm.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LocationConstraintForFilterForm {
    String message() default "{location.invalid}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}