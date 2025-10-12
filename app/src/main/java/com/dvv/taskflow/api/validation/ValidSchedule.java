package com.dvv.taskflow.api.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = ValidScheduleValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSchedule {
    String message() default "Debe definir 'cronExpr' o 'fixedRateMs', pero no ambos.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
