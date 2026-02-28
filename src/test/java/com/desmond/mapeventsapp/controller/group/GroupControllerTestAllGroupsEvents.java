package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestAllGroupsEvents extends GroupControllerTestBase
{
    private static long TEST_EVENT_ID = 5l;
    private static long TEST_USER_ID = 3l;

    private void allGroupEventsBase(String uri, String username, boolean groupExists, long groupId, boolean userBelongs, boolean eventIsPrivate, int groupEventCount, int eStatus, int eEventCount) throws Exception
    {
        User sessionUser = createSessionUserAndMock(username, TEST_USER_ID);
        Group group = new Group();
        group.setId(groupId);
        mockFindById(group, groupId, groupExists);
        //do not need to handle group == null because exception is thrown already in that case
        if(groupEventCount == 0 || (!userBelongs && eventIsPrivate))
        {
            Mockito.when(eventService.findEventsByOwner(group)).thenReturn(new ArrayList<>());
            Mockito.when(eventService.createEventResourcesWithAcl(any(), any())).thenReturn(new ArrayList<>());
        }
        else
        {
            Event event = new Event();
            event.setId(TEST_EVENT_ID);
            List<Event> eventList = new ArrayList<>();
            eventList.add(event);
            List<EventResource> eventResources = new ArrayList<>();
            eventResources.add(new EventResource(event, null));
            Mockito.when(eventService.findEventsByOwner(group)).thenReturn(eventList);
            Mockito.when(eventService.createEventResourcesWithAcl(any(), any())).thenReturn(eventResources);
        }
        Consumer<ResultActions> handleMockResponse = (eStatus == 200 && eEventCount > 0) ? ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.eventResourceList", hasSize(eEventCount)));
            } catch (Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.eventResourceList").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(get(uri))
            .andExpect(status().is(eStatus)));
    }

    //GC.AGE.1
    @Test
    public void allGroupEvents() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/events", groupId);
        boolean groupExists = true;
        boolean userBelongs = true;
        boolean eventIsPrivate = true;
        int groupEventCount = 1;
        int eStatus = 200;
        int eEventCount = 1;
        allGroupEventsBase(uri, username, groupExists, groupId, userBelongs, eventIsPrivate, groupEventCount, eStatus, eEventCount);
    }

    //GC.AGE.2
    @Test
    public void allGroupEventsNoEvents() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/events", groupId);
        boolean groupExists = true;
        boolean userBelongs = true;
        boolean eventIsPrivate = true;
        int groupEventCount = 0;
        int eStatus = 200;
        int eEventCount = 0;
        allGroupEventsBase(uri, username, groupExists, groupId, userBelongs, eventIsPrivate, groupEventCount, eStatus, eEventCount);
    }

    //GC.AGE.3
    @Test
    public void allGroupEventsEventNotPrivate() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/events", groupId);
        boolean groupExists = true;
        boolean userBelongs = true;
        boolean eventIsPrivate = false;
        int groupEventCount = 1;
        int eStatus = 200;
        int eEventCount = 1;
        allGroupEventsBase(uri, username, groupExists, groupId, userBelongs, eventIsPrivate, groupEventCount, eStatus, eEventCount);
    }

    //GC.AGE.5
    @Test
    public void allGroupEventsGroupDoesNotExist() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/events", groupId);
        boolean groupExists = false;
        boolean userBelongs = true;
        boolean eventIsPrivate = true;
        int groupEventCount = 1;
        int eStatus = 404;
        int eEventCount = 0;
        allGroupEventsBase(uri, username, groupExists, groupId, userBelongs, eventIsPrivate, groupEventCount, eStatus, eEventCount);
    }

    //GC.AGE.6
    @Test
    public void allGroupEventsGroupIdNull() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/null/events");
        boolean groupExists = true;
        boolean userBelongs = true;
        boolean eventIsPrivate = true;
        int groupEventCount = 1;
        int eStatus = 400;
        int eEventCount = 0;
        allGroupEventsBase(uri, username, groupExists, groupId, userBelongs, eventIsPrivate, groupEventCount, eStatus, eEventCount);
    }

    //GC.AGE.7
    @Test
    public void allGroupEventsGroupIdBlank() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups//events");
        boolean groupExists = true;
        boolean userBelongs = true;
        boolean eventIsPrivate = true;
        int groupEventCount = 1;
        int eStatus = 400;
        int eEventCount = 0;
        allGroupEventsBase(uri, username, groupExists, groupId, userBelongs, eventIsPrivate, groupEventCount, eStatus, eEventCount);
    }

    //GC.AGE.8
    @Test
    public void allGroupEventsJwtNull() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/events", groupId);
        boolean groupExists = true;
        boolean userBelongs = true;
        boolean eventIsPrivate = true;
        int groupEventCount = 1;
        int eStatus = 200;
        int eEventCount = 1;
        allGroupEventsBase(uri, username, groupExists, groupId, userBelongs, eventIsPrivate, groupEventCount, eStatus, eEventCount);
    }
}
