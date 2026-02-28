package com.desmond.mapeventsapp.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto
{
    @NotNull
    private Long id;

    @NotBlank
    private String message;

    @NotNull
    private boolean isRead;
}
