package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.controller.GroupController;
import com.desmond.mapeventsapp.controller.UserController;
import com.desmond.mapeventsapp.persistence.entity.EventOwner;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.ResourceSupport;

import static org.springframework.hateoas.mvc.ControllerLinkBuilder.linkTo;

@NoArgsConstructor
@Getter
public abstract class EventOwnerResource extends ResourceSupport
{
    public String name;
    public String type;

    public EventOwnerResource(EventOwner eventOwner)
    {
        if(eventOwner instanceof User)
        {
            User user = (User) eventOwner;
            type = "user";
            name = user.getUsername();
            add(linkTo(UserController.class).slash(user.getUsername()).slash("events").slash("owned").withRel("events_owned"));
        }
        else if(eventOwner instanceof Group)
        {
            Group group = (Group) eventOwner;
            type = "group";
            name = group.getGroupName();
            add(linkTo(GroupController.class).slash(group.getId()).slash("events").withRel("events_owned"));
        }
    }

    public static EventOwnerResource fromEventOwner(EventOwner eventOwner, User sessionUser)
    {
        if(eventOwner instanceof User)
        {
            User user = (User)eventOwner;
            return new UserResource(user);
        }
        else if (eventOwner instanceof Group)
        {
            Group group = (Group)eventOwner;
            return new GroupResource(group, sessionUser);
        }
        return null;
    }
}
