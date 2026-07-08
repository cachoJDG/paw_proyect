package ar.edu.itba.paw.webapp.form.annotations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LanguageValidatorForUpdateUser.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LanguageConstraintForUpdateUser {
    String message() default "{language.invalid}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}