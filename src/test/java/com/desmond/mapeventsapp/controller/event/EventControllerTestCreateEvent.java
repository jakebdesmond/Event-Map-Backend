package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.service.AuthenticationService;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerTestCreateEvent extends EventControllerTestBase
{
    private void createEventBase(Consumer<ResultActions> handleMockResponse, Consumer<EventDto> modifyDto, EventOwner owner, int eventId, String eventName, boolean isNullDto) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        EventDto dto = EventGenerator.createEventDto();
        //need to create the event before we modify the dto:
        Event event = new Event(dto, owner);
        event.setId(eventId);
        event.setEventName(eventName);
        event.setOwner(null);
        dto.setNameForCreate(owner.getEoName());
        modifyDto.accept(dto);
        String groupOrUserCreate = owner instanceof User ? "user" : (owner instanceof Group ? "group" : "");
        dto.setGroupOrUserCreate(groupOrUserCreate);
        dto = isNullDto ? null : dto;
        Mockito.when(eventService.saveEvent(any(EventDto.class), any())).thenReturn(event);
        handleMockResponse.accept(mockMvc.perform(post("/events")
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .content(MockMVCHelper.asJsonString(dto))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andDo(MockMvcResultHandlers.print()));
    }

    //EC.CE.1
    @Test
    public void createEventUser() throws Exception
    {
        User owner = new User(UserGenerator.generateUserDto());
        int eventId = 5;
        String eventName = "testEvent1";
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$.event.id").value(eventId))
                        .andExpect(jsonPath("$.event.eventName").value(eventName));
            } catch (Exception e) { e.printStackTrace(); }
        };
        createEventBase(handleMockResponse, dto -> {}, owner, eventId, eventName, false);
    }

    //EC.CE.2
    @Test
    public void createEventInvalidDto() throws Exception
    {
        User owner = new User(UserGenerator.generateUserDto());
        int eventId = 5;
        String eventName = "testEvent1";
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) { e.printStackTrace(); }
        };
        createEventBase(handleMockResponse, dto -> dto.setEventName(null), owner, eventId, eventName, false);
    }

    //EC.CE.3
    @Test
    public void createEventNullDto() throws Exception
    {
        User owner = new User(UserGenerator.generateUserDto());
        int eventId = 5;
        String eventName = "testEvent1";
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) { e.printStackTrace(); }
        };
        createEventBase(handleMockResponse, dto -> {}, owner, eventId, eventName, true);
    }

    private void baseCreateEventNullJwt(String jwt, Consumer<EventDto> modifyDto, EventOwner owner, int eventId, String eventName) throws Exception
    {
        User user = new User(UserGenerator.generateUserDto());
        user.setId(2l);
        EventDto dto = EventGenerator.createEventDto();
        //need to create the event before we modify the dto:
        Event event = new Event(dto, owner);
        event.setId(eventId);
        event.setEventName(eventName);
        event.setOwner(null);
        dto.setNameForCreate(owner.getEoName());
        modifyDto.accept(dto);
        String groupOrUserCreate = owner instanceof User ? "user" : (owner instanceof Group ? "group" : "");
        dto.setGroupOrUserCreate(groupOrUserCreate);
        Mockito.when(userService.findUserByUsername(user.getUsername())).thenReturn(user);
        Mockito.when(eventService.saveEvent(any(EventDto.class), any(User.class))).thenThrow(AccessDeniedException.class);
        mockMvc.perform(post("/events")
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .content(MockMVCHelper.asJsonString(dto))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isUnauthorized());
    }

    //EC.CE.4
    @Test
    public void createEventNullJwt() throws Exception
    {
        User owner = new User(UserGenerator.generateUserDto());
        int eventId = 5;
        String eventName = "testEvent1";
        baseCreateEventNullJwt(null, dto -> {}, owner, eventId, eventName);
    }

    //EC.CE.5
    @Test
    public void createEventNullJwtInvalidDto() throws Exception
    {
        User owner = new User(UserGenerator.generateUserDto());
        int eventId = 5;
        String eventName = "testEvent1";
        baseCreateEventNullJwt(null, dto -> dto.setEventName(null), owner, eventId, eventName);
    }
}
