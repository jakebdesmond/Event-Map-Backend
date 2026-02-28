package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.persistence.dto.NotificationDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import java.net.URL;
import java.util.Date;

@Entity
@Data
@EqualsAndHashCode(exclude={"user"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification implements IEntity
{
    public enum NotificationTypes
    {
        NONE,
        REPLY_TO_MESSAGE,
        USER_ATTENDING_EVENT,
        GROUP_JOIN_REQUEST,
        SELF_GROUP_JOIN,
        GROUP_JOIN,
        GROUP_JOIN_DENY,
        GROUP_JOIN_APPROVE,
        GROUP_MESSAGE,
        EVENT_MESSAGE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(updatable = false, nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn
    @JsonIgnore
    private User user;

    private String message;

    private Date createDate;

    private String link;

    private NotificationTypes notificationType;

    // database ID of the Entity related to this notification
    private Long relatedEntityId;

    private boolean isRead;

    public Long getId()
    {
        return id;
    }

    public void patchWithDto(NotificationDto dto)
    {
        message = dto.getMessage();
        isRead = dto.isRead();
    }
}
