package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.controller.exception.UserNotLoggedInException;
import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.hateoas.UserResource;
import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.persistence.dto.UserDto;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.*;
import com.desmond.mapeventsapp.service.exception.*;
import com.desmond.mapeventsapp.validation.StringIsNotValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Resources;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import java.security.Principal;

@RestController
@Validated
@RequestMapping("/users")
@Slf4j
public class UserController
{
    @Autowired
    UserService userService;

    @Autowired
    GroupService groupService;

    @Autowired
    EventService eventService;

    @Autowired
    NotificationService notificationService;

    //UserController-specific exception handling:
    @ResponseStatus(value = HttpStatus.CONFLICT, reason = "A user already exists with the username provided.")
    @ExceptionHandler(UsernameExistsException.class)
    public void handleUsernameExistsException() {}

    @ResponseStatus(value = HttpStatus.CONFLICT, reason = "A user already exists with the email provided.")
    @ExceptionHandler(EmailExistsException.class)
    public void handleEmailExistsException() {}

    @GetMapping("/{username}")
    public UserResource findUser(@PathVariable @StringIsNotValue(invalidValue = "null") String username) throws EntityNotFoundException
    {
        User user = userService.findUserEntity(username);
        return new UserResource(user);
    }

    @GetMapping("/{username}/groups")
    public Resources<GroupResource> userGroups(@PathVariable @StringIsNotValue(invalidValue = "null") String username) throws EntityNotFoundException
    {
        //less efficient than calling groupService.findByUsername
        User sessionUser = userService.findSessionUser();
        User user = userService.findUserEntity(username);
        Iterable<Group> userGroups = user.findAllGroups();
        Iterable<GroupResource> userGroupsResources = groupService.createGroupResourcesWithAcl(userGroups, sessionUser);
        return new Resources<>(userGroupsResources);
    }

    @GetMapping("/{username}/events/owned")
    public Resources<EventResource> eventsOwned(@PathVariable @StringIsNotValue(invalidValue = "null") String username) throws EntityNotFoundException
    {
        User user = userService.findUserEntity(username);
        User sessionUser = userService.findSessionUser();
        Iterable<Event> eventsOwned = eventService.findEventsByOwner(user);
        Iterable<EventResource> eventResources = eventService.createEventResourcesWithAcl(eventsOwned, sessionUser);
        return new Resources<>(eventResources);
    }

    @GetMapping("/{username}/events/attending")
    public Resources<EventResource> eventsAttending(@PathVariable @StringIsNotValue(invalidValue = "null") String username) throws EntityNotFoundException
    {
        User user = userService.findUserEntity(username);
        User sessionUser = userService.findSessionUser();
        Iterable<Event> events = user.getEventsAttending();
        Iterable<EventResource> eventResources = eventService.createEventResourcesWithAcl(events, sessionUser);
        return new Resources<>(eventResources);
    }

    @PostMapping("/registration")
    public UserResource userRegistration(@Valid @RequestBody UserDto userDto) throws UsernameExistsException, EmailExistsException
    {
        User newUser = userService.saveUser(userDto);
        return new UserResource(newUser);
    }

    @PostMapping("/profile_picture")
    public UserResource uploadProfilePicture(@RequestParam("file") MultipartFile file) throws FileStorageException
    {
        User sessionUser = userService.findSessionUser();
        if(sessionUser == null)
        {
            throw new UserNotLoggedInException("User must be logged in to perform this action.");
        }
        return new UserResource(userService.saveProfilePicture(sessionUser, file));
    }
}
