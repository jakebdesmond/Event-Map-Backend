package com.desmond.mapeventsapp.persistence.dto;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.validation.StringIsNotValue;
import com.desmond.mapeventsapp.validation.StringMatchesEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupDto
{
    @NotBlank
    @StringIsNotValue(invalidValue = "null")
    private String groupName;

    @NotBlank
    private String description;

    @NotBlank
    @StringMatchesEnum(message = "The submitted privacy policy name does not exist.", enumClass = Group.PrivacyPolicies.class)
    private String privacyPolicy;
}
