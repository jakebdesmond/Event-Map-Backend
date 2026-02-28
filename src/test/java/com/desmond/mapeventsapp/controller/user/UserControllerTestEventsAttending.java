package com.desmond.mapeventsapp.controller.user;

import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserControllerTestEventsAttending extends UserControllerTestBase
{
    String LOGGED_IN_USER = "loggedInUser1";

    private void eventsAttendingBase(Consumer<ResultActions> handleMockResponse, String jwt, boolean jwtExpired, boolean usernameIsEmpty, boolean userExists, boolean sessionUserExists, int eventCount) throws Exception
    {
        boolean jwtValid = jwt != null && jwt != "" && !jwtExpired;
        String username = usernameIsEmpty ? "" : "testUser1";
        User user = username != "" ? new User(UserGenerator.generateUserDto(username)) : null;
        user.setEventsAttending(new ArrayList<>());
        String loggedInUsername = jwtValid ? AuthenticationService.getUsernameFromJwt(jwt) : null;
        User loggedInUser = jwtValid ? new User(UserGenerator.generateUserDto(loggedInUsername)) : null;
        List<Event> events = EventGenerator.createEventList(eventCount);
        List<EventResource> eventResources = EventResource.toEventResources(events, loggedInUser);
        if(user != null && userExists)
        {
            Mockito.when(userService.findUserEntity(username)).thenReturn(user);
            user.setEventsAttending(events);
            Mockito.when(eventService.createEventResourcesWithAcl(any(), any())).thenReturn(eventResources);
        }
        else
        {
            Mockito.when(userService.findUserEntity(username)).thenThrow(EntityNotFoundException.class);
            Mockito.when(eventService.createEventResourcesWithAcl(any(), any())).thenReturn(new ArrayList<>());
        }
        if(loggedInUsername != null && !sessionUserExists)
        {
            Mockito.when(userService.findUserByUsername(loggedInUsername)).thenThrow(UserDoesNotExistException.class);
        }
        else
        {
            Mockito.when(userService.findUserByUsername(loggedInUsername)).thenReturn(loggedInUser);
        }
        handleMockResponse.accept(mockMvc.perform(get(String.format("/users/%s/events/attending", username)).headers(MockMVCHelper.buildHeaders(jwt))));
    }

    //UC.EA.1
    @Test
    public void eventsAttending() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(LOGGED_IN_USER);
        boolean jwtExpired = false;
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserExists = true;
        int eventCount = 0;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk());
            } catch (Exception e) {e.printStackTrace();}
        };
        eventsAttendingBase(handleMockResponse, jwt, jwtExpired, usernameIsEmpty, userExists, sessionUserExists, eventCount);
    }

    //UC.EA.2
    @Test
    public void eventsAttendingOneEvent() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(LOGGED_IN_USER);
        boolean jwtExpired = false;
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserExists = true;
        int eventCount = 1;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.eventResourceList", hasSize(eventCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        eventsAttendingBase(handleMockResponse, jwt, jwtExpired, usernameIsEmpty, userExists, sessionUserExists, eventCount);
    }
}
