package com.desmond.mapeventsapp.persistence.dto;

import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.validation.StringMatchesEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeMembershipResponseOperation
{
    @StringMatchesEnum(message = "changeOperation provided is not valid.", enumClass = GroupService.ChangeMembershipResponseOperations.class)
    private String chamgeMembershipResponseOperationString;
}
