package com.desmond.mapeventsapp.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;

@Entity
@Data
@EqualsAndHashCode
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupJoinRequest
{
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(updatable = false, nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private User sessionUser;

    @ManyToOne
    @JoinColumn(nullable = false)
    @JsonIgnore
    private Group group;
}
