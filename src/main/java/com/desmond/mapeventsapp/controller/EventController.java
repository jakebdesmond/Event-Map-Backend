package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.controller.exception.CreateEventOwnerIsNullException;
import com.desmond.mapeventsapp.controller.exception.UserNotLoggedInException;
import com.desmond.mapeventsapp.hateoas.EventOwnerResource;
import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.hateoas.UserResource;
import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.filter.EventFilter;
import com.desmond.mapeventsapp.persistence.filter.EventFiltersHolder;
import com.desmond.mapeventsapp.persistence.filter.exception.StartsBeforeBeforeStartsAfterException;
import com.desmond.mapeventsapp.service.EventService;
import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.service.UserService;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Resource;
import org.springframework.hateoas.Resources;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import java.security.Principal;
import java.util.*;

@RestController
@Validated
@RequestMapping("/events")
@Slf4j
public class EventController
{
    @Autowired
    private EventService eventService;

    @Autowired
    private UserService userService;

    @Autowired
    private GroupService groupService;

    //EventController-specific exception handling
    @ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "The event owner provided does not exist.")
    @ExceptionHandler(CreateEventOwnerIsNullException.class)
    public void handleCreateEventOwnerIsNullException() {}

    @GetMapping("/{eventId}")
    public EventResource findEvent(@PathVariable long eventId) throws EntityNotFoundException
    {
        User sessionUser = userService.findSessionUser();
        Event event = eventService.findEventById(eventId);
        return eventService.createEventResourceWithAcl(event, sessionUser);
    }

    @GetMapping
    public Resources<EventResource> findAllEvents() throws JwtException
    {
        User sessionUser = userService.findSessionUser();
        Iterable<Event> events = eventService.findAllEvents();
        Iterable<EventResource> eventResources = eventService.createEventResourcesWithAcl(events, sessionUser);
        return new Resources<>(eventResources);
    }

    /*
     * cases to handle on frontend and how to detect them:
     *  -StartsBeforeBeforeStartsAfterException: tbd
     */
    @GetMapping("/filter")
    public Resources<EventResource> filterEvents(@RequestParam(required = false) List<String> categories,
                                                 @RequestParam(required = false) String name, @RequestParam(required = false) String startsAfter,
                                                 @RequestParam(required = false) String startsBefore) throws StartsBeforeBeforeStartsAfterException, JwtException
    {
        //need to create our filters based on the params that have been passed in
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, name, startsAfter, startsBefore);
        User sessionUser = userService.findSessionUser();
        Iterable<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        Iterable<EventResource> eventResources = eventService.createEventResourcesWithAcl(events, sessionUser);
        return new Resources<>(eventResources);
    }

    @GetMapping("{eventId}/owner")
    public EventOwnerResource owner(@PathVariable long eventId) throws EntityNotFoundException, UserDoesNotExistException
    {
        User sessionUser = userService.findSessionUser();
        Event event = eventService.findEventById(eventId);
        EventOwner eventOwner = eventService.getEventOwnerWithAcl(event);
        return EventOwnerResource.fromEventOwner(eventOwner, sessionUser);
    }

    //returns the id of the messageBoard
    @GetMapping("{eventId}/messageBoard")
    public Resource<MessageBoard> messageBoard(@PathVariable long eventId) throws EntityNotFoundException
    {
        Event event = eventService.findEventById(eventId);
        MessageBoard messageBoard = eventService.getEventMessageBoardWithAcl(event);
        //since using generic Resource, must account for null:
        if(messageBoard == null)
        {
            return null;
        }
        return new Resource<>(messageBoard);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public EventResource createEvent(@RequestBody @Valid EventDto dto) throws JwtException
    {
        User sessionUser = userService.findSessionUser();
        try {
            Event event = eventService.saveEvent(dto, sessionUser);
            return new EventResource(event, sessionUser);
        }
        catch(AccessDeniedException ade)
        {
            throw new UserNotLoggedInException(String.format("The user must be logged-in to access this resource.\n%s", ade.getMessage()));
        }
    }

    @PostMapping("/{eventId}/event_picture")
    public EventResource uploadEventPicture(@PathVariable long eventId, @RequestParam("file") MultipartFile file) throws FileStorageException, JwtException, EntityNotFoundException
    {
        //must determine whether the owner is a group or user here and not inside eventService, because different method securities
        User sessionUser = userService.findSessionUser();
        Event event = eventService.findEventById(eventId);
        if(event.getOwner() instanceof User)
        {
            eventService.saveUserEventPicture(event, file);
        }
        else if(event.getOwner() instanceof Group)
        {
            eventService.saveGroupEventPicture(event, file);
        }
        return new EventResource(event, sessionUser);
    }

    @PostMapping("/{eventId}/attending")
    public EventResource postAttendingEvent(@PathVariable long eventId, @RequestBody Boolean attending) throws JwtException, EntityNotFoundException
    {
        User sessionUser = userService.findSessionUser();
        Event event = eventService.findEventById(eventId);
        if(attending)
        {
            event = eventService.addUserAttendingEvent(sessionUser, event);
        }
        else
        {
            event = eventService.removeUserAttendingEvent(sessionUser, event);
        }
        EventResource eventResource = eventService.createEventResourceWithAcl(event, sessionUser);
        return eventResource;
    }

    @GetMapping("/{eventId}/attending")
    public Resources<UserResource> usersAttendingEvent(@PathVariable long eventId) throws EntityNotFoundException, JwtException
    {
        Event event = eventService.findEventById(eventId);
        List<User> usersAttendingEvent = eventService.getAttendingUsersWithAcl(event);
        Iterable<UserResource> userResources = UserResource.toUserResourceList(usersAttendingEvent);
        return new Resources<>(userResources);
    }
}
