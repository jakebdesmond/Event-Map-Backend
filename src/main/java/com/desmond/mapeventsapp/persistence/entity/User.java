package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.persistence.dto.UserDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Data
@EqualsAndHashCode(of={"username", "email"}, callSuper = true)
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User extends EventOwner
{
    public User(UserDto userDto)
    {
        super(userDto.getUsername());
        this.username = userDto.getUsername();
        this.password = userDto.getPassword();
        this.email = userDto.getEmail();
        this.role = userDto.getRole();
        this.description = userDto.getDescription();
        this.displayName = userDto.getDisplayName();

        if(displayName == null || displayName.equals(""))
        {
            displayName = username;
        }

        eventsAttending = new ArrayList<>();
    }

    @Override
    public String toString()
    {
        return username;
    }

    //need this because we have defined that the Event is the owning entity in the attending relationship
    //don't need this on the Event side because it happens automatically (since the Event is the owner)
    @PreRemove
    private void onRemove()
    {
        for(Event eventAttending : eventsAttending)
        {
            //this does nothing because we are not saving the Event to the db
            eventAttending.getAttendingUsers().remove(this);
        }
    }

    //@Column is used to build the DB Schema
    @Column(nullable = false, unique = true)
    //@NotNull is used for validation
    //I will need to implement custom validation to enforce unique usernames
    private String username;

    @Column(nullable = false)
    @JsonIgnore
    @ToString.Exclude
    private String password;

    @Column(nullable = false)
    private String email;

    //should create an enum for this:
    @Column(nullable = false)
    private String role;

    private String description;
    private String displayName;
    private URI profilePictureUri;

    @ManyToMany(mappedBy = "attendingUsers")
    @JsonIgnore
    @ToString.Exclude
    @Builder.Default
    private List<Event> eventsAttending = new ArrayList<>();

    //User is owned
    @OneToMany(mappedBy = "id.user", cascade=CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @ToString.Exclude
    @Builder.Default
    private List<GroupUser> groupsBelongingTo = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade=CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @ToString.Exclude
    @Builder.Default
    private List<Notification> notifications = new ArrayList<>();

    @OneToMany(mappedBy = "sessionUser", cascade=CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    @ToString.Exclude
    @Builder.Default
    private Collection<GroupJoinRequest> openJoinRequests = new ArrayList<>();

    public boolean addGroupsBelongingTo(GroupUser groupUser)
    {
        //I don't like checking if null here
        if(groupsBelongingTo == null)
            groupsBelongingTo = new ArrayList<>();
        if(!groupsBelongingTo.contains(groupUser))
        {
            return groupsBelongingTo.add(groupUser);
        }
        return false;
    }

    public boolean removeGroupsBelongingTo(GroupUser groupUserToRemove)
    {
        if(groupsBelongingTo.contains(groupUserToRemove))
        {
            return groupsBelongingTo.remove(groupUserToRemove);
        }
        return false;
    }

    public boolean attendEvent(Event event)
    {
        if(!eventsAttending.contains(event))
        {
            return eventsAttending.add(event);
        }
        return false;
    }

    public boolean unattendEvent(Event event)
    {
        if(eventsAttending.contains(event))
        {
            return eventsAttending.remove(event);
        }
        return false;
    }

    public Collection<Group> findAllGroups()
    {
        Collection<Group> groups = new ArrayList<>();
        for(GroupUser groupUser : groupsBelongingTo)
        {
            groups.add(groupUser.getId().getGroup());
        }
        return groups;
    }

    public GroupUser findGroupUserForGroup(Group group)
    {
        for(GroupUser groupUser : groupsBelongingTo)
        {
            Group g = groupUser.getId().getGroup();
            if(group.equals(g))
            {
                return groupUser;
            }
        }
        return null;
    }
}
