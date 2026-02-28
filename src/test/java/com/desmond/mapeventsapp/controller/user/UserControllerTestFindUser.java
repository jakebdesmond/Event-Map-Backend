package com.desmond.mapeventsapp.controller.user;

import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.function.Consumer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserControllerTestFindUser extends UserControllerTestBase
{
    private void findUserBase(Consumer<ResultActions> handleMockResponse, String uri, String username, boolean userExists) throws Exception
    {
        boolean useUsername = username != null && username != "";
        User user = useUsername ? new User(UserGenerator.generateUserDto(username)) : new User(UserGenerator.generateUserDto());
        user.setId(1l);
        if(userExists)
        {
            if(useUsername)
            {
                Mockito.when(userService.findUserEntity(username)).thenReturn(user);
            }
        }
        else
        {
            Mockito.when(userService.findUserEntity(username)).thenThrow(EntityNotFoundException.class);
        }
        handleMockResponse.accept(mockMvc.perform(get(uri)));
    }

    @Test
    public void findUser() throws Exception
    {
        String username = "testUser1";
        String uri = String.format("/users/%s", username);
        boolean userExists = true;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$.user.username").value(username));
            } catch (Exception e) {e.printStackTrace();}
        };
        findUserBase(handleMockResponse, uri, username, userExists);
    }

    @Test
    public void findUserUserDoesNotExist() throws Exception
    {
        String username = "testUser1";
        String uri = String.format("/users/%s", username);
        boolean userExists = false;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isNotFound());
            } catch (Exception e) {e.printStackTrace();}
        };
        findUserBase(handleMockResponse, uri, username, userExists);
    }

    @Test
    public void findUserUsernameIsNull() throws Exception
    {
        String username = "null";
        String uri = String.format("/users/%s", username);
        boolean userExists = true;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) {e.printStackTrace();}
        };
        findUserBase(handleMockResponse, uri, username, userExists);
    }
}
