package com.kmp.cargonaut.User;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.Period;

public class Adult_Validator implements ConstraintValidator<Adult, LocalDate> {

    @Override
    public boolean isValid(LocalDate birthday, ConstraintValidatorContext context) {
        if (birthday == null) {
            return true; // @NotNull übernimmt die Prüfung auf Null
        }
        return Period.between(birthday, LocalDate.now()).getYears() >= 18;
    }
}

