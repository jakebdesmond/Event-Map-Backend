package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.filter.EventFiltersHolder;
import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.persistence.specification.EventSpecificationBuilder;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.util.FrontendUrlMapper;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class EventService
{
    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private GroupService groupService;

    @Autowired
    private FileService fileService;

    @Autowired
    private AclPermissionEvaluator permissionEvaluator;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private NotificationService notificationService;

    public Event findEventById(long id) throws EntityNotFoundException
    {
        Event event = eventRepository.findById(id).orElse(null);
        if(event != null)
        {
            return event;
        }
        throw new EntityNotFoundException(String.format("Entity with id %d not found", id));
    }

    public List<Event> findAllEvents()
    {
        return eventRepository.findAll();
    }

    public static Event saveEvent(EventDto dto, EventOwner owner, EventRepository eventRepository, PermissionService permissionService)
    {
        MessageBoard messageBoard = new MessageBoard();
        Event event = new Event(dto, owner);
        EventMessageBoardManager eventMessageBoardManager = EventMessageBoardManager.builder()
                .event(event)
                .messageBoard(messageBoard)
                .build();
        messageBoard.setPrivacyPolicy(event.getEventAuthorization() == Event.EventAuthorization.PUBLIC ? MessageBoard.PrivacyPolicies.PUBLIC : MessageBoard.PrivacyPolicies.PRIVATE);
        messageBoard.setMessageBoardManager(eventMessageBoardManager);
        event.setMessageBoardManager(eventMessageBoardManager);

        event = eventRepository.save(event);
        permissionService.addParentAclForEntity(event, owner);
        permissionService.addParentAclForEntity(messageBoard, event);
        return event;
    }

    //user needs to be logged-in
    @PreAuthorize("isAuthenticated()")
    public Event saveEvent(@Valid EventDto dto, @NotNull User sessionUser) throws EntityNotFoundException
    {
        EventOwner owner = null;
        switch(dto.getGroupOrUserCreate())
        {
            case "user":
                owner = sessionUser;
                break;

            case "group":
                String groupName = dto.getNameForCreate();
                Group group = groupService.findByGroupName(groupName);
                if(group.userCanCreateEventForGroup(sessionUser))
                {
                    owner = group;
                }
                break;
        }
        return saveEvent(dto, owner, this.eventRepository, this.permissionService);
    }

    private Event saveEventPicture(@NotNull Event event, @NotNull MultipartFile picture) throws FileStorageException
    {
        Path relativeGroupFolderPath = FileService.createFolderPathForEvent(event.getId());
        try
        {
            Path filePath = fileService.storeFile(relativeGroupFolderPath, picture);
            event.setProfilePictureUri(new URI(filePath.toString()));
        }
        catch(Exception e)
        {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new FileStorageException(e.getMessage());
        }
        return eventRepository.save(event);
    }

    //saveUserEventPicture and saveGroupEventPicture are the same currently, but they are separated because they will likely change in the future
    @PreAuthorize("hasPermission(#event.owner, 'ADMINISTRATION')")
    public Event saveUserEventPicture(@NotNull Event event, @NotNull MultipartFile picture) throws FileStorageException
    {
        return saveEventPicture(event, picture);
    }

    @PreAuthorize("hasPermission(#event.owner, 'ADMINISTRATION')")
    public Event saveGroupEventPicture(@NotNull Event event, @NotNull MultipartFile picture) throws FileStorageException
    {
        return saveEventPicture(event, picture);
    }

    public List<Event> findAllEventsWithFilter(@NotNull EventFiltersHolder eventFiltersHolder)
    {
        if(eventFiltersHolder.getEventFilterList().size() == 0 && !eventFiltersHolder.isHasCategories())
        {
            return findAllEvents();
        }
        Specification<Event> eventSpecification = new EventSpecificationBuilder(eventFiltersHolder.getEventFilterList()).build();
        List<Event> allEvents = new ArrayList<>();
        if(eventSpecification != null)
        {
            allEvents = eventRepository.findAll(eventSpecification);
        }
        return allEvents;
    }

    public List<Event> findEventsByOwner(EventOwner owner)
    {
        return eventRepository.findByOwner(owner);
    }

    public boolean userHasPermissionOrUserHasAdminOrEventIsPublic(Event event, Permission permission)
    {
        boolean userHasAdmin = permissionEvaluator.hasPermission(SecurityContextHolder.getContext().getAuthentication(), event, BasePermission.ADMINISTRATION);
        boolean userHasPermission = permissionEvaluator.hasPermission(SecurityContextHolder.getContext().getAuthentication(), event, permission);
        boolean eventIsPublic = event.getEventAuthorization() == Event.EventAuthorization.PUBLIC;
        return userHasAdmin || userHasPermission || eventIsPublic;
    }

    @PreAuthorize("hasPermission(#event, 'READ') or hasPermission(#event, 'ADMINISTRATION') or #event.eventAuthorization == T(com.desmond.mapeventsapp.persistence.entity.Event.EventAuthorization).PUBLIC")
    public EventResource createEventResourceWithAcl(@NotNull Event event, @Nullable User sessionUser)
    {
        return new EventResource(event, sessionUser);
    }

    public Iterable<EventResource> createEventResourcesWithAcl(@NotNull Iterable<Event> events, @Nullable User sessionUser)
    {
        List<EventResource> eventResources = new ArrayList<>();
        for(Event event : events)
        {
            if(userHasPermissionOrUserHasAdminOrEventIsPublic(event, BasePermission.READ))
            {
                eventResources.add(createEventResourceWithAcl(event, sessionUser));
            }
        }
        return eventResources;
    }

    @PreAuthorize("hasPermission(#event, 'READ') or hasPermission(#event, 'ADMINISTRATION') or #event.eventAuthorization == T(com.desmond.mapeventsapp.persistence.entity.Event.EventAuthorization).PUBLIC")
    public Event addUserAttendingEvent(@NotNull User user, @NotNull Event event)
    {
        boolean userWasAdded = event.addUserAttending(user) && user.attendEvent(event);
        if(userWasAdded)
        {
            eventRepository.save(event);
            handleAddUserAttendingEventNotifications(event, user);
        }
        return event;
    }

    private void handleAddUserAttendingEventNotifications(Event event, User userAttending)
    {
        if(event.getOwner() instanceof User)
        {
            // notify owner
            String notificationText = NotificationTextBuilder.userIsAttendingEventText(userAttending, event);
            String url = FrontendUrlMapper.eventAttendingUrl(event);
            notificationService.createNotification(notificationText, (User)event.getOwner(), url, Notification.NotificationTypes.USER_ATTENDING_EVENT, event.getId());
        }
        else if(event.getOwner() instanceof Group)
        {
            // asynchronously notify all members of the group
            // should this logic be stored here?
            Group groupOwner = (Group)event.getOwner();
            Iterable<User> members = GroupUser.toUserList(groupOwner.getMembers());
            String notificationText = NotificationTextBuilder.userIsAttendingEventText(userAttending, event);
            String url = FrontendUrlMapper.eventAttendingUrl(event);
            notificationService.createNotificationForUsersAsync(notificationText, members, url, Notification.NotificationTypes.USER_ATTENDING_EVENT, event.getId());
        }
    }

    //need to update this so that can only do this if requesting user is ADMIN or is the user being removed
    @PreAuthorize("hasPermission(#event, 'READ') or hasPermission(#event, 'ADMINISTRATION') or #event.eventAuthorization == T(com.desmond.mapeventsapp.persistence.entity.Event.EventAuthorization).PUBLIC")
    public Event removeUserAttendingEvent(@NotNull User user, @NotNull Event event)
    {
        boolean userWasRemoved = event.removeUserAttending(user) && user.unattendEvent(event);
        if(userWasRemoved)
        {
            return eventRepository.save(event);
        }
        return event;
    }

    //entity getters protected with ACL:

    @PreAuthorize("hasPermission(#event, 'READ') or hasPermission(#event, 'ADMINISTRATION') or #event.eventAuthorization == T(com.desmond.mapeventsapp.persistence.entity.Event.EventAuthorization).PUBLIC")
    public EventOwner getEventOwnerWithAcl(@NotNull Event event)
    {
        return event.getOwner();
    }

    @PreAuthorize("hasPermission(#event, 'READ') or hasPermission(#event, 'ADMINISTRATION') or #event.eventAuthorization == T(com.desmond.mapeventsapp.persistence.entity.Event.EventAuthorization).PUBLIC")
    public MessageBoard getEventMessageBoardWithAcl(@NotNull Event event)
    {
        return event.getMessageBoardManager().getMessageBoard();
    }

    @PreAuthorize("hasPermission(#event, 'READ') or hasPermission(#event, 'ADMINISTRATION') or #event.eventAuthorization == T(com.desmond.mapeventsapp.persistence.entity.Event.EventAuthorization).PUBLIC")
    public List<User> getAttendingUsersWithAcl(@NotNull Event event)
    {
        return event.getAttendingUsers();
    }

    //idk why this screws up intregration testing sometimes
    /*@Scheduled(fixedRate = 60000)
    public void deleteExpiredEvents()
    {
        Date date = new Date();
        eventRepository.deleteByEndDateBefore(date);
    }*/
}
