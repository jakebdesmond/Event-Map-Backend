package com.desmond.mapeventsapp.controller.user;

import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import org.junit.Test;
import org.mockito.Mockito;

import javax.persistence.EntityNotFoundException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserControllerTestCommon extends UserControllerTestBase
{
    @Test
    public void testUserDoesNotExist() throws Exception
    {
        String url = "/users/user";
        Mockito.when(userService.findUserEntity(anyString())).thenThrow(EntityNotFoundException.class);
        mockMvc.perform(get(url)).andExpect(status().isNotFound());
    }
}
