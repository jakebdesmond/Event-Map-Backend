package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;

import javax.persistence.EntityNotFoundException;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerCommon extends EventControllerTestBase
{
    //test common to multiple EventController methods:
    @Test
    public void testEventDoesNotExist() throws Exception
    {
        String requestPath = "/events/0";
        Mockito.when(eventService.findEventById(anyLong())).thenThrow(EntityNotFoundException.class);
        mockMvc.perform(get(requestPath))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testEventExistsButUserNotAuthorized() throws Exception
    {
        String requestPath = "/events/0";
        Mockito.when(eventService.createEventResourceWithAcl(any(), any())).thenThrow(AccessDeniedException.class);
        mockMvc.perform(get(requestPath))
                .andExpect(status().isForbidden());
    }
}
