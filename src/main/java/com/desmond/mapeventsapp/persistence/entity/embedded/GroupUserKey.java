package com.desmond.mapeventsapp.persistence.entity.embedded;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import java.io.Serializable;

@Embeddable
@EqualsAndHashCode
@ToString
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupUserKey implements Serializable
{
    @ManyToOne
    @JoinColumn
    @JsonIgnore
    private Group group;

    @ManyToOne
    @JoinColumn
    private User user;
}
