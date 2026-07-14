package ar.edu.itba.paw.webapp.form.annotations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DateValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDate {

    String message() default "{date.invalid}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};


    String pattern() default "uuuu-MM-dd";
}