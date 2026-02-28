package com.desmond.mapeventsapp.controller.helpers;

import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import com.desmond.mapeventsapp.service.UserService;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.JwtException;
import org.mockito.Mockito;

public class UserMockHelper
{
    public static User createSessionUserAndMock(UserService userService, String username, long userId)
    {
        User sessionUser = username != null ? new User(UserGenerator.generateUserDto(username)) : null;
        if(sessionUser != null)
        {
            sessionUser.setId(userId);
            // this call is made in AuthenticationService when retrieving session app User from JWT
            Mockito.when(userService.findUserByUsername(username)).thenReturn(sessionUser);
            Mockito.when(userService.findSessionUser()).thenReturn(sessionUser);
        }
        return sessionUser;
    }
}
