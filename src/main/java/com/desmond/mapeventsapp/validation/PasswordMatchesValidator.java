package com.desmond.mapeventsapp.validation;

import com.desmond.mapeventsapp.persistence.dto.UserDto;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, UserDto>
{
    public boolean isValid(UserDto userDto, ConstraintValidatorContext context)
    {
        return userDto.getPassword().equals(userDto.getMatchingPassword());
    }
}
