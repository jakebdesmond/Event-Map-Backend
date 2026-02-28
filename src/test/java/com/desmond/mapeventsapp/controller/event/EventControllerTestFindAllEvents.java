package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import com.desmond.mapeventsapp.service.exception.NullJwtException;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultMatcher;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerTestFindAllEvents extends EventControllerTestBase
{
    private void findAllEventsBase(String jwt, int eventCount, ResultMatcher expectedStatus, ResultMatcher eventListMatcher) throws Exception
    {
        prepMocksFindAllEvents(jwt, eventCount);
        HttpHeaders headers = MockMVCHelper.buildHeaders(jwt);
        mockMvc.perform(get("/events").headers(headers))
                .andExpect(expectedStatus)
                .andExpect(eventListMatcher);
    }

    private void prepMocksFindAllEvents(String jwt, int eventCount) throws NullJwtException
    {
        if(jwt != null)
        {
            try
            {
                String username = AuthenticationService.getUsernameFromJwt(jwt);
                User user = new User(UserGenerator.generateUserDto(username));
                Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
            }
            catch(ExpiredJwtException e)
            {
                User user = new User(UserGenerator.generateUserDto(TEST_USER));
                Mockito.when(userService.findUserByUsername(any())).thenReturn(user);
            }
        }

        List<Event> events = new LinkedList<>();
        List<EventResource> eventResources = new ArrayList<>();
        for(int i = 0; i < eventCount; i++)
        {
            Event event = new Event(EventGenerator.createEventDto(), null);
            events.add(event);
            eventResources.add(new EventResource(event, null));
        }
        Mockito.when(eventService.findAllEvents()).thenReturn(events);
        Mockito.when(eventService.createEventResourcesWithAcl(any(), any())).thenReturn(eventResources);
    }

    //EC.FAE.1
    @Test
    public void findAllEventsZeroEventsNoAuth() throws Exception
    {
        String jwt = null;
        int eventCount = 0;
        ResultMatcher expectedHttpStatus = status().isOk();
        ResultMatcher eventListMatcher = jsonPath("$._embedded.eventResourceList").doesNotExist();
        findAllEventsBase(jwt, eventCount, expectedHttpStatus, eventListMatcher);
    }

    //EC.FAE.2
    @Test
    public void findAllEventsOneEventNoAuth() throws Exception
    {
        String jwt = null;
        int eventCount = 1;
        ResultMatcher expectedHttpStatus = status().isOk();
        ResultMatcher eventListMatcher = jsonPath("$._embedded.eventResourceList", hasSize(eventCount));
        findAllEventsBase(jwt, eventCount, expectedHttpStatus, eventListMatcher);
    }

    //EC.FAE.3
    @Test
    public void findAllEventsTwoEventsNoAuth() throws Exception
    {
        String jwt = null;
        int eventCount = 2;
        ResultMatcher expectedHttpStatus = status().isOk();
        ResultMatcher eventListMatcher = jsonPath("$._embedded.eventResourceList", hasSize(eventCount));
        findAllEventsBase(jwt, eventCount, expectedHttpStatus, eventListMatcher);
    }
}
