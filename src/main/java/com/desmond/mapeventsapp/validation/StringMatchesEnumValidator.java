package com.desmond.mapeventsapp.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.LinkedList;
import java.util.List;

public class StringMatchesEnumValidator implements ConstraintValidator<StringMatchesEnum, String>
{
    List<String> validValues;

    @Override
    public void initialize(StringMatchesEnum stringMatchesAnnotation)
    {
        validValues = new LinkedList<>();
        Class<? extends Enum> enumClass = stringMatchesAnnotation.enumClass();
        for(Object enumValue : enumClass.getEnumConstants())
        {
            validValues.add(enumValue.toString());
        }
    }

    @Override
    public boolean isValid(String enumValue, ConstraintValidatorContext context)
    {
        return validValues.contains(enumValue);
    }
}
