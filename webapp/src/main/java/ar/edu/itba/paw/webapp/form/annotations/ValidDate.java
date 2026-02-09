package ar.edu.itba.paw.webapp.form.annotations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DateValidator.class) // Acá le decís quién hace el trabajo sucio
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDate {

    String message() default "{date.invalid}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    // Hay que usar uuuu en vez de yyyy para que el año se valide correctamente
    String pattern() default "uuuu-MM-dd";
}