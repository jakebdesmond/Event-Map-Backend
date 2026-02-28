package com.desmond.mapeventsapp.persistence.dto;

import com.desmond.mapeventsapp.validation.PasswordMatches;
import com.desmond.mapeventsapp.validation.StringIsNotValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@PasswordMatches
public class UserDto
{
    @NotBlank
    @StringIsNotValue(invalidValue = "null")
    @Length(min=3, max=16)
    //unique username is enforced in the user service
    private String username;

    @NotBlank
    @Length(min=6, max=16)
    private String password;
    private String matchingPassword;

    @NotBlank
    @Email
    //unique email is enforced in the user service
    private String email;

    //should create an enum for this:
    @NotBlank
    private String role;

    private String description;
    private String displayName;
}
