package com.desmond.mapeventsapp.controller.event;

import org.junit.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.ResultActions;

import java.util.function.Consumer;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class EventControllerTestFindEvent extends EventControllerTestBase
{
    private Consumer<ResultActions> eventIdMockResponseHandler(int eventId) throws Exception
    {
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra
                        .andExpect(jsonPath("$.event.id").value(eventId));
            } catch(Exception e) { e.printStackTrace(); }
        };
        return handleMockResponse;
    }

    //EC.FE.1
    @Test
    public void findEventOneEventOneMatch() throws Exception
    {
        int eventId = 5;
        String requestPath = String.format("/events/%d", eventId);
        findBaseOneEventOneMatch(e -> {}, eventIdMockResponseHandler(eventId), requestPath, eventId);
    }

    //EC.FE.2
    @Test
    public void findEventOneEventNullEventId() throws Exception
    {
        String requestPath = "/events/null";
        findBaseOneEventNullEventId(requestPath);
    }
}
