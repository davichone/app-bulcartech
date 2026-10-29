package com.bulcartech.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FormRulesValidator.class)
public @interface ValidForm {
    String message() default "Revise los datos del formulario";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
