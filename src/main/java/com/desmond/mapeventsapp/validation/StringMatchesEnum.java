package com.desmond.mapeventsapp.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({FIELD, ANNOTATION_TYPE, PARAMETER})
@Retention(RUNTIME)
@Constraint(validatedBy = StringMatchesEnumValidator.class)
@Documented
public @interface StringMatchesEnum
{
    Class<? extends Enum> enumClass();
    String message() default "String does not match any Enum value.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
