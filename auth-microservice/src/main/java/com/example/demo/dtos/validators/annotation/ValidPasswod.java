package com.example.demo.dtos.validators.annotation;

import com.example.demo.dtos.validators.PasswordValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({
        ElementType.FIELD,
        ElementType.METHOD,
        ElementType.PARAMETER,
        ElementType.ANNOTATION_TYPE,
        ElementType.TYPE_USE,
        ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = PasswordValidator.class)
public @interface ValidPasswod {
    String message() default "password must be at least 8 characters long and contain at least one letter";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}