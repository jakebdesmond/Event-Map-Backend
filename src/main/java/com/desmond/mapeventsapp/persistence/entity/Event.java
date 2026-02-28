package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.IMessageBoardOwner;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.util.FrontendUrlMapper;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
@EqualsAndHashCode(of={"id", "eventName"})
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event implements IEntity, IMessageBoardOwner
{
    //need to have validation here
    public Event(@NotNull EventDto dto, @NotNull EventOwner owner)
    {
        eventName = dto.getEventName();
        description = dto.getDescription();
        lat = dto.getLat();
        lng = dto.getLng();
        beginDate = dto.getBeginDate();
        endDate = dto.getEndDate();
        eventCategory = EventCategory.valueOf(dto.getEventCategory());
        this.owner = owner;
        setEventAuthorization(EventAuthorization.valueOf(dto.getEventAuthorization()));
    }

    public enum EventCategory
    {
        ART("Art"),
        CAUSES("Causes"),
        CELEBRATION("Celebration"),
        DANCE("Dance"),
        DRINKS("Drinks"),
        FILM("Film"),
        FITNESS("Fitness"),
        FOOD("Food"),
        GAMES("Games"),
        HEALTH("Health"),
        LITERATURE("Literature"),
        MUSIC("Music"),
        NETWORKING("Networking"),
        OTHER("Other"),
        PARTY("Party"),
        PHOTOGRAPHY("Photography"),
        SCIENCE("Science"),
        SEMINAR("Seminar"),
        SPORTS("Sports"),
        THEATER("Theater");

        EventCategory(String name)
        {
            this.name = name;
        }

        @Getter
        private String name;
    }

    public enum EventAuthorization
    {
        PRIVATE,
        PUBLIC
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(updatable = false, nullable = false)
    private long id;

    public Long getId()
    {
        return id;
    }

    @Column(nullable = false)
    private String eventName;

    @Column(nullable = false)
    private String description;

    private URI profilePictureUri;

    @ManyToOne()
    @JoinColumn(nullable = false)
    @JsonIgnore
    @ToString.Exclude
    private EventOwner owner;

    @Column(nullable = false)
    private double lat;

    @Column(nullable = false)
    private double lng;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date beginDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date endDate;

    @Column(nullable = false)
    private EventCategory eventCategory;

    @Column(nullable = false)
    private EventAuthorization eventAuthorization;

    @OneToOne(cascade = {CascadeType.ALL})
    @JoinColumn(name = "messageBoardManagerId", referencedColumnName = "id")
    @JsonIgnore
    @ToString.Exclude
    private EventMessageBoardManager messageBoardManager;

    //Event is owner
    @ManyToMany()
    @JsonIgnore
    @ToString.Exclude
    private List<User> attendingUsers = new ArrayList<>();

    @Override
    public String messageBoardUrl()
    {
        return FrontendUrlMapper.eventMessageBoardUrl(this);
    }

    @Override
    public String ownerName()
    {
        return eventName;
    }

    public void setEventAuthorization(EventAuthorization eventAuthorization)
    {
        this.eventAuthorization = eventAuthorization;
        syncPrivacyWithMessageBoard();
    }

    private void syncPrivacyWithMessageBoard()
    {
        if(messageBoardManager != null && messageBoardManager.getMessageBoard() != null)
        {
            messageBoardManager.getMessageBoard().setPrivacyPolicy(this.eventAuthorization == EventAuthorization.PUBLIC ? MessageBoard.PrivacyPolicies.PUBLIC : MessageBoard.PrivacyPolicies.PRIVATE);
        }
    }

    //return true if the user was added to the attendingUsers list
    public boolean addUserAttending(User user)
    {
        if(!attendingUsers.contains(user))
        {
            return attendingUsers.add(user);
        }
        return false;
    }

    //return true if user was removed from list
    public boolean removeUserAttending(User user)
    {
        if(attendingUsers.contains(user))
        {
            return attendingUsers.remove(user);
        }
        return false;
    }

    //move this logic into the Event ACL manager
    public boolean userHasBasicAuth(@NotNull User user)
    {
        if(owner instanceof User)
        {
            User userOwner = (User)owner;
            return userOwner.equals(user);
        }
        else if(owner instanceof Group)
        {
            Group groupOwner = (Group)owner;
            return groupOwner.containsMember(user);
        }
        return false;
    }

    //this is just a wrapper to use until Event ACL manager
    public boolean userCanSaveEventPicture(@NotNull User sessionUser)
    {
        return userHasBasicAuth(sessionUser);
    }

    public boolean userIsAttending(User user)
    {
        for(User attendingUser : attendingUsers)
        {
            if(attendingUser.equals(user))
                return true;
        }
        return false;
    }

    //move this logic into the Event ACL manager
    public boolean userCanView(User user)
    {
        if(eventAuthorization == Event.EventAuthorization.PRIVATE)
        {
            if(user != null)
            {
                return userHasBasicAuth(user);
            }
        }
        else
        {
            return true;
        }
        return false;
    }
}
