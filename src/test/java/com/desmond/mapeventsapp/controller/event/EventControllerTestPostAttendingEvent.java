package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerTestPostAttendingEvent extends EventControllerTestBase
{
    private void postAttendingEventBase(Consumer<ResultActions> handleMockResponse, String jwt, long eventId, String uri, String body, boolean eventExists, boolean userExists, boolean userHasAutho) throws Exception
    {
        String username;
        try {
            username = (jwt != null && jwt != "") ? AuthenticationService.getUsernameFromJwt(jwt) : null;
        }
        catch(ExpiredJwtException e)
        {
            username = null;
        }
        User user = username != null ? new User(UserGenerator.generateUserDto(username)) : new User(UserGenerator.generateUserDto());
        user.setId(2l);
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        if(eventExists)
        {
            Mockito.when(eventService.findEventById(anyLong())).thenReturn(event);
        }
        else
        {
            Mockito.when(eventService.findEventById(anyLong())).thenThrow(EntityNotFoundException.class);
        }
        if(userExists)
        {
            Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        }
        else
        {
            Mockito.when(userService.findUserByUsername(username)).thenThrow(UserDoesNotExistException.class);
        }
        if(userHasAutho)
        {
            Mockito.when(eventService.addUserAttendingEvent(any(), any())).thenReturn(event);
            Mockito.when(eventService.removeUserAttendingEvent(any(), any())).thenReturn(event);
            Mockito.when(eventService.createEventResourceWithAcl(any(), any())).thenReturn(new EventResource(event, user));
        }
        else
        {
            Mockito.when(eventService.addUserAttendingEvent(any(), any())).thenThrow(AccessDeniedException.class);
            Mockito.when(eventService.removeUserAttendingEvent(any(), any())).thenThrow(AccessDeniedException.class);
            Mockito.when(eventService.createEventResourceWithAcl(any(), any())).thenThrow(AccessDeniedException.class);
        }
        handleMockResponse.accept(mockMvc.perform(post(uri)
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .content(body)
                .contentType(MediaType.APPLICATION_JSON_VALUE)));
    }

    //EC.PAE.1
    @Test
    public void postAttendingEvent() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        String body = "true";
        boolean eventExists = true;
        boolean userExists = true;
        boolean userHasAutho = true;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isOk());
            } catch(Exception e) {e.printStackTrace();}
        };
        postAttendingEventBase(mockResponseHandler, jwt, eventId, uri, body, eventExists, userExists, userHasAutho);
    }

    //EC.PAE.2
    @Test
    public void postAttendingEventUserIsNotAuthorized() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        String body = "true";
        boolean eventExists = true;
        boolean userExists = true;
        boolean userHasAutho = false;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isForbidden());
            } catch(Exception e) {e.printStackTrace();}
        };
        postAttendingEventBase(mockResponseHandler, jwt, eventId, uri, body, eventExists, userExists, userHasAutho);
    }

    //EC.PAE.3
    @Test
    public void postAttendingEventInvalidBody() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        String body = "notABoolean";
        boolean eventExists = true;
        boolean userExists = true;
        boolean userHasAutho = true;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch(Exception e) {e.printStackTrace();}
        };
        postAttendingEventBase(mockResponseHandler, jwt, eventId, uri, body, eventExists, userExists, userHasAutho);
    }

    //EC.PAE.4
    @Test
    public void postAttendingEventEmptyBody() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        String body = "";
        boolean eventExists = true;
        boolean userExists = true;
        boolean userHasAutho = true;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch(Exception e) {e.printStackTrace();}
        };
        postAttendingEventBase(mockResponseHandler, jwt, eventId, uri, body, eventExists, userExists, userHasAutho);
    }

    //EC.PAE.5
    @Test
    public void postAttendingEventNullEventId() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/null/attending");
        String body = "true";
        boolean eventExists = true;
        boolean userExists = true;
        boolean userHasAutho = true;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch(Exception e) {e.printStackTrace();}
        };
        postAttendingEventBase(mockResponseHandler, jwt, eventId, uri, body, eventExists, userExists, userHasAutho);
    }
}
