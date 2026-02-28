package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.controller.EventController;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.User;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.springframework.hateoas.ResourceSupport;
import org.springframework.lang.Nullable;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.hateoas.mvc.ControllerLinkBuilder.linkTo;

@EqualsAndHashCode
@ToString
@Getter
public class EventResource extends ResourceSupport
{
    private Event event;
    private boolean userIsAttending = false;

    public EventResource(@NotNull Event event, @Nullable User sessionUser)
    {
        if(event != null)
        {
            this.event = event;
            final long id = event.getId();
            add(linkTo(EventController.class).slash(id).slash("attending").withRel("attending_users"));
            add(linkTo(EventController.class).slash(id).slash("owner").withRel("owner"));
            add(linkTo(EventController.class).slash(id).slash("messageBoard").withRel("message_board"));

            //might want to just include an endpoint for this instead of doing this operation for EVERY EventResource
            userIsAttending = sessionUser != null && event.userIsAttending(sessionUser);
        }
        else
        {
            event = null;
        }
    }

    public static List<EventResource> toEventResources(Iterable<Event> events, User sessionUser)
    {
        List<EventResource> eventResources = new ArrayList<>();
        for(Event event: events)
        {
            EventResource eventResource = new EventResource(event, sessionUser);
            eventResources.add(eventResource);
        }
        return eventResources;
    }
}
