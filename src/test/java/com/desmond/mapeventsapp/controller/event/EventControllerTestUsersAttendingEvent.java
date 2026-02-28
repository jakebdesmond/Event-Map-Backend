package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerTestUsersAttendingEvent extends EventControllerTestBase
{
    private void usersAttendingEventBase(Consumer<ResultActions> handleMockResponse, String jwt, long eventId, String uri, boolean eventExists, boolean sessionUserHasAuth, int userCount) throws Exception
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
        user.setId(8l);
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        List<User> attendingUsers = UserGenerator.generateListOfUsers(userCount);
        if(eventExists)
        {
            Mockito.when(eventService.findEventById(anyLong())).thenReturn(event);
        }
        else
        {
            Mockito.when(eventService.findEventById(anyLong())).thenThrow(EntityNotFoundException.class);
        }
        if(sessionUserHasAuth)
        {
            Mockito.when(eventService.getAttendingUsersWithAcl(any())).thenReturn(attendingUsers);
        }
        else
        {
            Mockito.when(eventService.getAttendingUsersWithAcl(any())).thenThrow(AccessDeniedException.class);
        }
        handleMockResponse.accept(mockMvc.perform(get(uri)
                .headers(MockMVCHelper.buildHeaders(jwt))));
    }

    //EC.UAE.1
    @Test
    public void userAttendingEventZeroUsers() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        boolean eventExists = true;
        boolean userHasAuth = true;
        int userCount = 0;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.userResourceList").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }

    //EC.UAE.2
    @Test
    public void userAttendingEventOneUsers() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        boolean eventExists = true;
        boolean userHasAuth = true;
        int userCount = 1;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.userResourceList", hasSize(userCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }

    //EC.UAE.3
    @Test
    public void userAttendingEventDoesNotExist() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        boolean eventExists = false;
        boolean userHasAuth = true;
        int userCount = 1;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isNotFound());
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }

    //EC.UAE.4
    @Test
    public void userAttendingEventNullEventId() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/null/attending");
        boolean eventExists = true;
        boolean userHasAuth = true;
        int userCount = 1;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }

    //EC.UAE.5
    @Test
    public void userAttendingEventBlankEventId() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events//attending");
        boolean eventExists = true;
        boolean userHasAuth = true;
        int userCount = 1;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }

    //EC.UAE.6
    @Test
    public void userAttendingEventNullJwtZeroUsers() throws Exception
    {
        String jwt = null;
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        boolean eventExists = true;
        boolean userHasAuth = true;
        int userCount = 0;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.userResourceList").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }

    //EC.UAE.7
    @Test
    public void userAttendingEventNullJwtOneUsers() throws Exception
    {
        String jwt = null;
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        boolean eventExists = true;
        boolean userHasAuth = true;
        int userCount = 1;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.userResourceList", hasSize(userCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }

    //EC.UAE.8
    @Test
    public void userAttendingEventSessionUserDoesNotHaveAuth() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        long eventId = 5l;
        String uri = String.format("/events/%d/attending", eventId);
        boolean eventExists = true;
        boolean userHasAuth = false;
        int userCount = 0;
        Consumer<ResultActions> mockResponseHandler = ra -> {
            try {
                ra.andExpect(status().isForbidden());
            } catch (Exception e) {e.printStackTrace();}
        };
        usersAttendingEventBase(mockResponseHandler, jwt, eventId, uri, eventExists, userHasAuth, userCount);
    }
}
