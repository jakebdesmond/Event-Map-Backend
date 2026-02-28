package com.desmond.mapeventsapp.persistence.dto;

import com.desmond.mapeventsapp.persistence.filter.EventFilter;
import com.desmond.mapeventsapp.validation.StringMatchesEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventFilterDto
{
    @NotBlank
    @StringMatchesEnum(message = "Event FilterType selection is invalid.", enumClass = EventFilter.FilterTypes.class)
    private String filterType;

    @NotBlank
    private String filterValue;
}
