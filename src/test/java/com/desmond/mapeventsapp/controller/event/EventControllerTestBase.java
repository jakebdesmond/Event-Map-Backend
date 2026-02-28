package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.controller.ControllerTestBase;
import com.desmond.mapeventsapp.controller.EventController;
import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.*;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventController.class)
public abstract class EventControllerTestBase extends ControllerTestBase
{
    protected static final String TEST_USER = "testUser1";

    @Autowired
    protected MockMvc mockMvc;

    @MockBean
    protected EventService eventService;

    @MockBean
    protected UserService userService;

    //helper methods for children:
    protected void findBaseNoEvents(String requestPath, int eventId) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        Mockito.when(eventService.findEventById(eventId)).thenThrow(EntityNotFoundException.class);
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        mockMvc.perform(get(requestPath))
                .andExpect(status().isNotFound());
    }

    protected void findBaseNoEventsNullJwt(String requestPath, int eventId) throws Exception
    {
        String jwt = null;
        Mockito.when(eventService.findEventById(eventId)).thenThrow(EntityNotFoundException.class);
        mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isNotFound());
    }

    protected void findBaseOneEventNoMatch(String requestPath, int eventId, int eventIdNoMatch) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(eventService.findEventById(eventIdNoMatch)).thenThrow(EntityNotFoundException.class);
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isNotFound());
    }

    protected void findBaseOneEventOneMatch(Consumer<Event> modifyEvent, Consumer<ResultActions> handleMockResponse, String requestPath, int eventId) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        modifyEvent.accept(event);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(eventService.createEventResourceWithAcl(any(), any())).thenReturn(new EventResource(event, user));
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        handleMockResponse.accept(mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isOk()));
    }

    protected void findBaseOneEventOneMatchUnAuthorized(String requestPath, int eventId) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(eventService.createEventResourceWithAcl(any(), any())).thenThrow(AccessDeniedException.class);
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isForbidden());
    }

    protected void findBaseOneEventOneMatchNullJwt(Consumer<Event> modifyEvent, Consumer<ResultActions> handleMockResponse, String requestPath, int eventId) throws Exception
    {
        String jwt = null;
        User user = new User(UserGenerator.generateUserDto());
        user.setId(2l);
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        modifyEvent.accept(event);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(eventService.createEventResourceWithAcl(any(), any())).thenReturn(new EventResource(event, user));
        Mockito.when(userService.findUserByUsername(null)).thenReturn(null);
        handleMockResponse.accept(mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isOk()));
    }

    protected void findBaseOneEventNullEventId(String requestPath) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        int eventId = 5;
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isBadRequest());
    }

    protected void findBaseOneEventNoMatchNullJwt(String requestPath, int eventId, int eventIdNoMatch) throws Exception
    {
        String jwt = null;
        User user = new User(UserGenerator.generateUserDto());
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(eventService.findEventById(eventIdNoMatch)).thenThrow(EntityNotFoundException.class);
        mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isNotFound());
    }

    protected void findBaseUserDoesNotExist(String requestPath, int eventId) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        Mockito.when(eventService.findEventById(eventId)).thenThrow(EntityNotFoundException.class);
        Mockito.when(userService.findUserByUsername(username)).thenThrow(UserDoesNotExistException.class);
        mockMvc.perform(get(requestPath).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isUnauthorized());
    }
}
