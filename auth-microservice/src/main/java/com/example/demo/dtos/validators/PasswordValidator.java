package com.example.demo.dtos.validators;

import com.example.demo.dtos.validators.annotation.ValidPasswod;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PasswordValidator implements ConstraintValidator<ValidPasswod, String> {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z]).{8,}$");

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null || s.isBlank())
            return true;
        return PASSWORD_PATTERN.matcher(s).matches();
    }
}
