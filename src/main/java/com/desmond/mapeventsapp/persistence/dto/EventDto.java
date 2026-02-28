package com.desmond.mapeventsapp.persistence.dto;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.validation.StringIsNotValue;
import com.desmond.mapeventsapp.validation.StringMatchesEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventDto
{
    @NotBlank
    @StringIsNotValue(invalidValue = "null")
    private String eventName;

    @NotBlank
    private String description;

    @NotNull
    private double lat;

    @NotNull
    private double lng;

    @NotNull
    private Date beginDate;

    @NotNull
    private Date endDate;

    @NotBlank
    @StringMatchesEnum(message = "Event Category selection is invalid.", enumClass = Event.EventCategory.class)
    private String eventCategory;

    @NotBlank
    @StringMatchesEnum(message = "Event Authorization selection is invalid.", enumClass = Event.EventAuthorization.class)
    private String eventAuthorization;

    @NotBlank
    @Pattern(regexp = "user|group", flags = Pattern.Flag.CASE_INSENSITIVE)
    private String groupOrUserCreate;

    @NotBlank
    private String nameForCreate;
}
