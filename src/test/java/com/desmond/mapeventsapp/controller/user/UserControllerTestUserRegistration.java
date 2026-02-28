package com.desmond.mapeventsapp.controller.user;

import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.UserDto;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.exception.EmailExistsException;
import com.desmond.mapeventsapp.service.exception.UsernameExistsException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserControllerTestUserRegistration extends UserControllerTestBase
{
    private void userRegistrationBase(Consumer<ResultActions> handleMockResponse, String username, boolean dtoIsNull, boolean dtoIsValid, boolean usernameExists, boolean emailExists) throws Exception
    {
        UserDto dto = !dtoIsNull ? UserGenerator.generateUserDto(username) : null;
        User user = dto != null ? new User(dto) : new User();
        if(!dtoIsValid)
        {
            dto.setUsername(null);
        }
        if(!usernameExists && !emailExists)
        {
            Mockito.when(userService.saveUser(any(UserDto.class))).thenReturn(user);
        }
        else if(usernameExists)
        {
            Mockito.when(userService.saveUser(any(UserDto.class))).thenThrow(UsernameExistsException.class);
        }
        else if(emailExists)
        {
            Mockito.when(userService.saveUser(any(UserDto.class))).thenThrow(EmailExistsException.class);
        }
        handleMockResponse.accept(mockMvc.perform(post("/users/registration")
                .characterEncoding("utf-8")
                .content(MockMVCHelper.asJsonString(dto))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andDo(MockMvcResultHandlers.print()));
    }

    //UC.UR.1
    @Test
    public void userRegistration() throws Exception
    {
        String username = "testUser1";
        boolean dtoIsNull = false;
        boolean dtoIsValid = true;
        boolean usernameExists= false;
        boolean emailExists = false;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$.user.username").value(username));
            } catch (Exception e) {e.printStackTrace();}
        };
        userRegistrationBase(handleMockResponse, username, dtoIsNull, dtoIsValid, usernameExists, emailExists);
    }

    //UC.UR.2
    @Test
    public void userRegistrationEmailExists() throws Exception
    {
        String username = "testUser1";
        boolean dtoIsNull = false;
        boolean dtoIsValid = true;
        boolean usernameExists= false;
        boolean emailExists = true;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isConflict());
            } catch (Exception e) {e.printStackTrace();}
        };
        userRegistrationBase(handleMockResponse, username, dtoIsNull, dtoIsValid, usernameExists, emailExists);
    }

    //UC.UR.3
    @Test
    public void userRegistrationUsernameExists() throws Exception
    {
        String username = "testUser1";
        boolean dtoIsNull = false;
        boolean dtoIsValid = true;
        boolean usernameExists= true;
        boolean emailExists = false;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isConflict());
            } catch (Exception e) {e.printStackTrace();}
        };
        userRegistrationBase(handleMockResponse, username, dtoIsNull, dtoIsValid, usernameExists, emailExists);
    }

    //UC.UR.4
    @Test
    public void userRegistrationDtoInvalid() throws Exception
    {
        String username = "testUser1";
        boolean dtoIsNull = false;
        boolean dtoIsValid = false;
        boolean usernameExists= false;
        boolean emailExists = false;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) {e.printStackTrace();}
        };
        userRegistrationBase(handleMockResponse, username, dtoIsNull, dtoIsValid, usernameExists, emailExists);
    }

    //UC.UR.5
    @Test
    public void userRegistrationDtoNull() throws Exception
    {
        String username = "testUser1";
        boolean dtoIsNull = true;
        boolean dtoIsValid = true;
        boolean usernameExists= false;
        boolean emailExists = false;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) {e.printStackTrace();}
        };
        userRegistrationBase(handleMockResponse, username, dtoIsNull, dtoIsValid, usernameExists, emailExists);
    }
}
