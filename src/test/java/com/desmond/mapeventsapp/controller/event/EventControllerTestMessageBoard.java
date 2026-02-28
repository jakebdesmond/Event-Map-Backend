package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerTestMessageBoard extends EventControllerTestBase
{
    private Consumer<ResultActions> createMockResponseHandlerMessageBoard(long id)
    {
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra
                        .andExpect(jsonPath("$.id").value(id));
            } catch(Exception e) { e.printStackTrace(); }
        };
        return handleMockResponse;
    }

    //EC.MB.1
    @Test
    public void findMessageBoardNoEvents() throws Exception
    {
        int eventId = 5;
        String requestPath = String.format("/events/%d/messageBoard", eventId);
        findBaseNoEvents(requestPath, eventId);
    }

    //EC.MB.2
    @Test
    public void findMessageBoardNoEventsNullJwt() throws Exception
    {
        int eventId = 5;
        String requestPath = String.format("/events/%d/messageBoard", eventId);
        findBaseNoEventsNullJwt(requestPath, eventId);
    }

    //EC.MB.3
    @Test
    public void findMessageBoardOneEventNoMatch() throws Exception
    {
        int eventId = 5, eventIdNoMatch = 6;
        String requestPath = String.format("/events/%d/messageBoard", eventIdNoMatch);
        findBaseOneEventNoMatch(requestPath, eventId, eventIdNoMatch);
    }

    //EC.MB.4
    @Test
    public void findMessageBoardOneEventOneMatch() throws Exception
    {
        MessageBoard mb = new MessageBoard();
        mb.setId(3l);
        Mockito.when(eventService.getEventMessageBoardWithAcl(any())).thenReturn(mb);
        int eventId = 5;
        String requestPath = String.format("/events/%d/messageBoard", eventId);
        findBaseOneEventOneMatch(e -> {}, createMockResponseHandlerMessageBoard(mb.getId()), requestPath, eventId);
    }

    //EC.MB.5
    @Test
    public void findMessageBoardOneEventOneMatchNullMessageBoard() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        int eventId = 5;
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        Mockito.when(eventService.getEventMessageBoardWithAcl(any())).thenReturn(null);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        mockMvc.perform(get(String.format("/events/%d/messageBoard", eventId)).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").doesNotExist());
    }

    //EC.MB.6
    @Test
    public void findMessageBoardOneEventOneMatchUnauthorized() throws Exception
    {
        int eventId = 5;
        String requestPath = String.format("/events/%d/messageBoard", eventId);
        Mockito.when(eventService.getEventMessageBoardWithAcl(any())).thenThrow(AccessDeniedException.class);
        findBaseOneEventOneMatchUnAuthorized(requestPath, eventId);
    }

    //EC.MB.7
    @Test
    public void findMessageBoardOneEventOneMatchNullJwt() throws Exception
    {
        MessageBoard mb = new MessageBoard();
        mb.setId(3l);
        Mockito.when(eventService.getEventMessageBoardWithAcl(any())).thenReturn(mb);
        int eventId = 5;
        String requestPath = String.format("/events/%d/messageBoard", eventId);
        findBaseOneEventOneMatchNullJwt(e -> {}, createMockResponseHandlerMessageBoard(mb.getId()), requestPath, eventId);
    }

    //EC.MB.8
    @Test
    public void findMessageBoardOneEventOneMatchNullEventIdInRequest() throws Exception
    {
        String requestPath = "/events/null/messageBoard";
        findBaseOneEventNullEventId(requestPath);
    }

    //EC.MB.9
    @Test
    public void findMessageBoardOneEventOneMatchBlankEventIdInRequest() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        User user = new User(UserGenerator.generateUserDto(username));
        user.setId(2l);
        int eventId = 5;
        Event event = new Event(EventGenerator.createEventDto(), user);
        event.setId(eventId);
        Mockito.when(eventService.findEventById(eventId)).thenReturn(event);
        Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        mockMvc.perform(get(String.format("/events//messageBoard")).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().isBadRequest());
    }

    //EC.MB.10
    @Test
    public void findMessageBoardOneEventOneMatchUnauthorizedNullJwt() throws Exception
    {
        int eventId = 5, eventIdNoMatch = 6;
        String requestPath = String.format("/events/%d/messageBoard", eventIdNoMatch);
        findBaseOneEventNoMatchNullJwt(requestPath, eventId, eventIdNoMatch);
    }
}
