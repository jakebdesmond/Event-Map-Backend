package com.desmond.mapeventsapp.service.event;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.repository.EventMessageBoardManagerRepository;
import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.EventService;
import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.service.NotificationService;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;

@RunWith(SpringRunner.class)
@ActiveProfiles("test")
public class EventServiceTest
{
    @TestConfiguration
    static class EventServiceTestConfiguration
    {
        @Bean
        public EventService eventService()
        {
            return new EventService();
        }
    }

    @Autowired
    private EventService eventService;

    @MockBean
    private GroupService groupService;

    @MockBean
    private EventRepository eventRepository;

    @MockBean
    private FileService fileService;

    @MockBean
    private AclPermissionEvaluator permissionEvaluator;

    @MockBean
    private PermissionService permissionService;

    @MockBean
    private NotificationService notificationService;

    private void findByIdBase(boolean eventExists)
    {
        long eventId = 5l;
        Event event = Mockito.mock(Event.class);
        Mockito.when(event.getId()).thenReturn(eventId);
        Mockito.when(eventRepository.findById(eventId)).thenReturn(eventExists ? Optional.of(event) : Optional.empty());
        Event aEvent = eventService.findEventById(eventId);
        if(eventExists)
        {
            assertEquals(event.getId(), aEvent.getId());
        }
    }

    //ES.FBI.1
    @Test
    public void findById()
    {
        boolean eventExists = true;
        findByIdBase(eventExists);
    }

    //ES.FBI.2
    @Test(expected = EntityNotFoundException.class)
    public void findByIdEventDoesNotExist()
    {
        boolean eventExists = false;
        findByIdBase(eventExists);
    }

    private void findAllBase(int eventCount)
    {
        List<Event> eEventList = new ArrayList<>();
        for(int i = 0; i < eventCount; i++)
        {
            eEventList.add(Mockito.mock(Event.class));
        }
        Mockito.when(eventRepository.findAll()).thenReturn(eEventList);
        List<Event> aEventList = eventService.findAllEvents();
        assertEquals(eEventList, aEventList);
    }

    //ES.FA.1
    @Test
    public void findAll()
    {
        int eventCount = 0;
        findAllBase(eventCount);
    }

    //ES.FA.2
    @Test
    public void findAllEventCountIs1()
    {
        int eventCount = 1;
        findAllBase(eventCount);
    }

    private void saveEventBase(Class<?> ownerClass, boolean ownerExists, boolean userHasAuth) throws EntityNotFoundException
    {
        EventDto eventDto = EventGenerator.createEventDto();
        eventDto.setGroupOrUserCreate(ownerClass == User.class ? "user" : (ownerClass == Group.class ? "group" : null));
        User userOwner = Mockito.mock(User.class);
        Group groupOwner = Mockito.mock(Group.class);

        if(ownerExists)
        {
            Mockito.when(groupService.findByGroupName(any(String.class))).thenReturn(groupOwner);
        }
        else
        {
            Mockito.when(groupService.findByGroupName(any(String.class))).thenThrow(EntityNotFoundException.class);
        }
        Mockito.when(groupOwner.userCanCreateEventForGroup(any())).thenReturn(userHasAuth);
        Event eEvent = Mockito.mock(Event.class);
        Mockito.when(eventRepository.save(any())).thenReturn(eEvent);
        Event aEvent = eventService.saveEvent(eventDto, userOwner);
        assertEquals(eEvent, aEvent);
    }

    //ES.SE.1
    @Test
    public void saveEvent() throws EntityNotFoundException
    {
        Class<?> ownerClass = User.class;
        boolean ownerExists = true;
        boolean userHasAuth = true;
        saveEventBase(ownerClass, ownerExists, userHasAuth);
    }

    //ES.SE.2
    @Test
    public void saveEventOwnerIsGroup() throws EntityNotFoundException
    {
        Class<?> ownerClass = Group.class;
        boolean ownerExists = true;
        boolean userHasAuth = true;
        saveEventBase(ownerClass, ownerExists, userHasAuth);
    }

    //ES.SE.3
    @Test
    public void saveEventOwnerIsGroupAndUserDoesNotHaveAuth() throws EntityNotFoundException
    {
        Class<?> ownerClass = Group.class;
        boolean ownerExists = true;
        boolean userHasAuth = false;
        saveEventBase(ownerClass, ownerExists, userHasAuth);
    }

    //ES.SE.4
    @Test(expected = EntityNotFoundException.class)
    public void saveEventOwnerIsGroupAndGroupDoesNotExist() throws EntityNotFoundException
    {
        Class<?> ownerClass = Group.class;
        boolean ownerExists = false;
        boolean userHasAuth = false;
        saveEventBase(ownerClass, ownerExists, userHasAuth);
    }

    //Test Case: ES2
    @Test
    public void saveUserEventPictureWithPermission() throws FileStorageException, IOException, URISyntaxException
    {
        User user = Mockito.mock(User.class);

        EventDto eventDto = EventGenerator.createEventDto();
        Event event = new Event(eventDto, user);
        Mockito.when(eventRepository.save(any(Event.class))).thenReturn(event);

        MultipartFile picture = Mockito.mock(MultipartFile.class);
        String pictureName = "picture";
        Mockito.when(picture.getOriginalFilename()).thenReturn(pictureName);

        Path relativeEventFolderPath = FileService.createFolderPathForEvent(event.getId());
        Path picturePath = Paths.get(pictureName);
        Mockito.when(fileService.storeFile(relativeEventFolderPath, picture)).thenReturn(picturePath);

        Event event2 = eventService.saveUserEventPicture(event, picture);
        URI eURI = new URI(pictureName);
        assertEquals(eURI, event2.getProfilePictureUri());
    }

    //Test Case: ES3
    @Test
    public void saveGroupEventPictureWithPermission() throws FileStorageException, IOException, URISyntaxException
    {
        User user = Mockito.mock(User.class);
        Group group = Mockito.mock(Group.class);
        Mockito.when(group.containsMember(user)).thenReturn(true);

        EventDto eventDto = EventGenerator.createEventDto();

        Event event = new Event(eventDto, group);
        Mockito.when(eventRepository.save(any(Event.class))).thenReturn(event);

        MultipartFile picture = Mockito.mock(MultipartFile.class);
        String pictureName = "picture";
        Mockito.when(picture.getOriginalFilename()).thenReturn(pictureName);

        Path relativeEventFolderPath = FileService.createFolderPathForEvent(event.getId());
        Path picturePath = Paths.get(pictureName);
        Mockito.when(fileService.storeFile(relativeEventFolderPath, picture)).thenReturn(picturePath);

        Event event2 = eventService.saveGroupEventPicture(event, picture);
        URI eURI = new URI(pictureName);
        assertEquals(eURI, event2.getProfilePictureUri());
    }

    //Test Case: ES6
    @Test
    public void changeUserEventPictureWithPermission() throws FileStorageException, IOException, URISyntaxException
    {
        User user = Mockito.mock(User.class);

        EventDto eventDto = EventGenerator.createEventDto();

        Event event = new Event(eventDto, user);
        Mockito.when(eventRepository.save(any(Event.class))).thenReturn(event);

        MultipartFile picture1 = Mockito.mock(MultipartFile.class);
        String pictureName1 = "picture1";
        Mockito.when(picture1.getOriginalFilename()).thenReturn(pictureName1);

        Path relativeEventFolderPath1 = FileService.createFolderPathForEvent(event.getId());
        Path picturePath1 = Paths.get(pictureName1);
        Mockito.when(fileService.storeFile(relativeEventFolderPath1, picture1)).thenReturn(picturePath1);

        eventService.saveUserEventPicture(event, picture1);

        MultipartFile picture2 = Mockito.mock(MultipartFile.class);
        String pictureName2 = "picture2";
        Mockito.when(picture2.getOriginalFilename()).thenReturn(pictureName2);

        Path relativeEventFolderPath2 = FileService.createFolderPathForEvent(event.getId());
        Path picturePath2 = Paths.get(pictureName2);
        Mockito.when(fileService.storeFile(relativeEventFolderPath2, picture2)).thenReturn(picturePath2);

        Event event2 = eventService.saveUserEventPicture(event, picture2);

        URI eURI = new URI(pictureName2);
        assertEquals(eURI, event2.getProfilePictureUri());
    }

    //addUserAttendingEvent

}
