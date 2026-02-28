package com.desmond.mapeventsapp.controller.user;

import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import com.desmond.mapeventsapp.service.exception.FileEmptyException;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.JwtException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserControllerTestUploadProfilePicture extends UserControllerTestBase
{
    private static final String USERNAME = "testUser1";

    private void uploadProfilePictureBase(Consumer<ResultActions> handleMockResponse, String jwt, String fileName, boolean fileNotEmpty, boolean fileNotNull, boolean sessionUserIsLoggedIn) throws Exception
    {
        String username;
        try {
            username = (jwt != null && jwt != "") ? AuthenticationService.getUsernameFromJwt(jwt) : null;
        }
        catch(JwtException e)
        {
            username = null;
        }
        User sessionUser = username != null ? new User(UserGenerator.generateUserDto(username)) : null;
        if(sessionUser != null)
        {
            sessionUser.setId(2l);
        }
        MockMultipartFile file = new MockMultipartFile("file", fileName, "text/plain", fileNotEmpty ? "some xml".getBytes() : new byte[0]);
        if(sessionUserIsLoggedIn)
        {
            Mockito.when(userService.findSessionUser()).thenReturn(sessionUser);
        }
        Mockito.when(userService.saveProfilePicture(any(User.class), any(MultipartFile.class))).thenAnswer(inv -> {
            sessionUser.setProfilePictureUri(new URI(fileName));
            return sessionUser;
        });

        if(fileNotNull)
        {
            handleMockResponse.accept(mockMvc.perform(multipart("/users/profile_picture")
                    .file(file)
                    .headers(MockMVCHelper.buildHeaders(jwt))));
        }
        else
        {
            handleMockResponse.accept(mockMvc.perform(multipart("/users/profile_picture")
                    .headers(MockMVCHelper.buildHeaders(jwt))));
        }
    }

    //UC.UPP.1
    @Test
    public void uploadProfilePicture() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(USERNAME);
        String fileName = "testPic1";
        boolean fileNotEmpty = true;
        boolean fileNotNull = true;
        boolean sessionUserIsLoggedIn = true;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$.user.profilePictureUri").value(fileName));
            } catch(Exception e) {e.printStackTrace();}
        };
        uploadProfilePictureBase(handleMockResponse, jwt, fileName, fileNotEmpty, fileNotNull, sessionUserIsLoggedIn);
    }

    //UC.UPP.1
    @Test
    public void uploadProfilePictureUserNotLoggedIn() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(USERNAME);
        String fileName = "testPic1";
        boolean fileNotEmpty = true;
        boolean fileNotNull = true;
        boolean sessionUserIsLoggedIn = false;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isUnauthorized());
            } catch(Exception e) {e.printStackTrace();}
        };
        uploadProfilePictureBase(handleMockResponse, jwt, fileName, fileNotEmpty, fileNotNull, sessionUserIsLoggedIn);
    }

    //UC.UPP.3
    @Test
    public void uploadProfilePictureFileEmpty() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(USERNAME);
        String fileName = "testPic1";
        boolean fileNotEmpty = false;
        boolean fileNotNull = true;
        boolean sessionUserIsLoggedIn = true;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$.user.profilePictureUri").value(fileName));
            } catch(Exception e) {e.printStackTrace();}
        };
        uploadProfilePictureBase(handleMockResponse, jwt, fileName, fileNotEmpty, fileNotNull, sessionUserIsLoggedIn);
    }

    //UC.UPP.4
    @Test
    public void uploadProfilePictureFileEmptyFileIsNull() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(USERNAME);
        String fileName = "testPic1";
        boolean fileNotEmpty = true;
        boolean fileNotNull = false;
        boolean sessionUserIsLoggedIn = true;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch(Exception e) {e.printStackTrace();}
        };
        uploadProfilePictureBase(handleMockResponse, jwt, fileName, fileNotEmpty, fileNotNull, sessionUserIsLoggedIn);
    }
}
