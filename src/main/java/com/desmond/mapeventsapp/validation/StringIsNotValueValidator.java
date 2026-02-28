package com.desmond.mapeventsapp.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class StringIsNotValueValidator implements ConstraintValidator<StringIsNotValue, String> {

    private StringIsNotValue stringIsNotValue;

    @Override
    public void initialize(StringIsNotValue stringIsNotValue)
    {
        this.stringIsNotValue = stringIsNotValue;
    }

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        return s != null && !s.equals(stringIsNotValue.invalidValue());
    }
}
