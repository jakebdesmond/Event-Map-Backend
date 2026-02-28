package com.desmond.mapeventsapp.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto
{
    @NotBlank
    private String text;

    private boolean isReply;

    //value will not be evaluated if isReply is false:
    private long replyToId;
}
