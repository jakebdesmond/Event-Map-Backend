package com.desmond.mapeventsapp.controller.event;

import java.util.function.Consumer;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerTestOwner extends EventControllerTestBase
{
    private Consumer<ResultActions> handleMockResponseOwner(String type, String name, long id)
    {
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra
                        .andExpect(jsonPath("$.name").value(name))
                        .andExpect(jsonPath("$."+type+".id").value(id));
            } catch(Exception e) { e.printStackTrace(); }
        };
        return handleMockResponse;
    }

    //EC.O.1
    @Test
    public void findOwnerOneEventOneMatch() throws Exception
    {
        User user = new User(UserGenerator.generateUserDto());
        user.setId(3l);
        Mockito.when(eventService.getEventOwnerWithAcl(any())).thenReturn(user);
        int eventId = 5;
        String requestPath = String.format("/events/%d/owner", eventId);
        findBaseOneEventOneMatch(e -> {}, handleMockResponseOwner("user", user.getUsername(), user.getId()), requestPath, eventId);
    }

    //EC.O.2
    @Test
    public void findOwnerOneEventOneMatchGroupOwner() throws Exception
    {
        String groupName = "testGroup1234";
        long groupId = 76;
        Group group = new Group();
        group.setEoName(groupName);
        group.setGroupName(groupName);
        group.setId(groupId);
        Mockito.when(eventService.getEventOwnerWithAcl(any())).thenReturn(group);
        int eventId = 5;
        String requestPath = String.format("/events/%d/owner", eventId);
        findBaseOneEventOneMatch(e -> {}, handleMockResponseOwner("group", groupName, groupId), requestPath, eventId);
    }

    //EC.O.3
    @Test
    public void findOwnerOneEventOneMatchNullOwner() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        int eventId = 5;
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        Mockito.when(eventService.getEventOwnerWithAcl(any())).thenReturn(null);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        mockMvc.perform(get(String.format("/events/%d/owner", eventId)).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").doesNotExist())
                .andExpect(jsonPath("$.user.id").doesNotExist());
    }

    //EC.O.4
    @Test
    public void findOwnerOneEventOneMatchUnauthorized() throws Exception
    {
        int eventId = 5;
        String requestPath = String.format("/events/%d/owner", eventId);
        Mockito.when(eventService.getEventOwnerWithAcl(any())).thenThrow(AccessDeniedException.class);
        findBaseOneEventOneMatchUnAuthorized(requestPath, eventId);
    }

    //EC.O.5
    @Test
    public void findOwnerOneEventOneMatchNullEventIdInRequest() throws Exception
    {
        String requestPath = "/events/null/owner";
        findBaseOneEventNullEventId(requestPath);
    }
}
