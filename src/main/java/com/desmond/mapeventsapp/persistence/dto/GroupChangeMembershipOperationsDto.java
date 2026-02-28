package com.desmond.mapeventsapp.persistence.dto;

import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.validation.StringMatchesEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupChangeMembershipOperationsDto
{
    @StringMatchesEnum(message = "changeOperation provided is not valid.", enumClass = GroupService.ChangeMembershipLevelOperations.class)
    private String groupChangeMembershipOperationString;
}
