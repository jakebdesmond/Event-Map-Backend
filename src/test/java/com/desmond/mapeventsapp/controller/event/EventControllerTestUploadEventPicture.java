package com.desmond.mapeventsapp.controller.event;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.service.AuthenticationService;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EventControllerTestUploadEventPicture extends EventControllerTestBase
{
    private void uploadEventPictureBase(Consumer<ResultActions> handleMockResponse, String jwt, boolean fileIsEmpty, boolean fileIsNull, String fileName, long eventId, String requestPath,
                                        boolean eventExists, boolean sessionUserHasAuth, Class eventOwnerType) throws Exception
    {
        String username;
        try {
            username = (jwt != null && jwt != "") ? AuthenticationService.getUsernameFromJwt(jwt) : null;
        }
        catch(ExpiredJwtException e)
        {
            username = null;
        }
        User user = username != null ? new User(UserGenerator.generateUserDto(username)) : new User(UserGenerator.generateUserDto());
        user.setId(2l);
        EventOwner owner = eventOwnerType == User.class ? user : Mockito.mock(Group.class);
        Event event = new Event(EventGenerator.createEventDto(), owner);
        event.setId(eventId);
        MockMultipartFile file = new MockMultipartFile("file", fileName, "text/plain", fileIsEmpty ? new byte[0] : "some xml".getBytes());
        Mockito.when(eventService.findEventById(anyLong())).thenReturn(event);
        if(!sessionUserHasAuth)
        {
            Mockito.when(eventService.saveUserEventPicture(any(), any())).thenThrow(AccessDeniedException.class);
            Mockito.when(eventService.saveGroupEventPicture(any(), any())).thenThrow(AccessDeniedException.class);
        }
        else
        {
            if(!fileIsEmpty)
            {
                if(eventOwnerType == User.class)
                {
                    Mockito.when(eventService.saveUserEventPicture(any(Event.class), any(MultipartFile.class))).thenAnswer(inv -> {
                        event.setProfilePictureUri(new URI(fileName));
                        return event;
                    });
                }
                else if(eventOwnerType == Group.class)
                {
                    Mockito.when(eventService.saveGroupEventPicture(any(Event.class), any(MultipartFile.class))).thenAnswer(inv -> {
                        event.setProfilePictureUri(new URI(fileName));
                        return event;
                    });
                }
            }
        }

        if(fileIsNull)
        {
            handleMockResponse.accept(mockMvc.perform(multipart(requestPath)
                    .headers(MockMVCHelper.buildHeaders(jwt))));
        }
        else
        {
            handleMockResponse.accept(mockMvc.perform(multipart(requestPath)
                    .file(file)
                    .headers(MockMVCHelper.buildHeaders(jwt))));
        }
    }

    //EC.UEP.1
    @Test
    public void uploadEventPicture() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean fileIsEmpty = false;
        boolean fileIsNull = false;
        String fileName = "testFile1234.jpg";
        long eventId = 6l;
        String requestPath = String.format("/events/%d/event_picture", eventId);
        boolean eventExists = true;
        boolean sessionUserHasAuth = true;
        Class eventOwnerType = User.class;
        Consumer<ResultActions> responseHandler = ra -> {
            try {
                ra.andExpect(status().isOk()).andExpect(jsonPath("$.event.profilePictureUri").value(fileName));
            } catch (Exception e) {e.printStackTrace();}
        };
        uploadEventPictureBase(responseHandler, jwt, fileIsEmpty, fileIsNull, fileName, eventId, requestPath, eventExists, sessionUserHasAuth, eventOwnerType);
    }

    //EC.UEP.2
    @Test
    public void uploadEventPictureRequestingDoesNotHaveAuth() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean fileIsEmpty = false;
        boolean fileIsNull = false;
        String fileName = "testFile1234.jpg";
        long eventId = 6l;
        String requestPath = String.format("/events/%d/event_picture", eventId);
        boolean eventExists = true;
        boolean sessionUserHasAuth = false;
        Class eventOwnerType = User.class;
        Consumer<ResultActions> responseHandler = ra -> {
            try {
                ra.andExpect(status().isForbidden());
            } catch (Exception e) {e.printStackTrace();}
        };
        uploadEventPictureBase(responseHandler, jwt, fileIsEmpty, fileIsNull, fileName, eventId, requestPath, eventExists, sessionUserHasAuth, eventOwnerType);
    }

    //EC.UEP.3
    @Test
    public void uploadEventPictureNullEventId() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean fileIsEmpty = false;
        boolean fileIsNull = false;
        String fileName = "testFile1234.jpg";
        long eventId = 6l;
        String requestPath = String.format("/events/null/event_picture");
        boolean eventExists = true;
        boolean sessionUserHasAuth = true;
        Class eventOwnerType = User.class;
        Consumer<ResultActions> responseHandler = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) {e.printStackTrace();}
        };
        uploadEventPictureBase(responseHandler, jwt, fileIsEmpty, fileIsNull, fileName, eventId, requestPath, eventExists, sessionUserHasAuth, eventOwnerType);
    }

    //EC.UEP.4
    @Test
    public void uploadEventPictureEmptyFile() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean fileIsEmpty = true;
        boolean fileIsNull = false;
        String fileName = "testFile1234.jpg";
        long eventId = 6l;
        String requestPath = String.format("/events/%d/event_picture", eventId);
        boolean eventExists = true;
        boolean sessionUserHasAuth = true;
        Class eventOwnerType = User.class;
        Consumer<ResultActions> responseHandler = ra -> {
            try {
                ra.andExpect(status().isOk());
            } catch (Exception e) {e.printStackTrace();}
        };
        uploadEventPictureBase(responseHandler, jwt, fileIsEmpty, fileIsNull, fileName, eventId, requestPath, eventExists, sessionUserHasAuth, eventOwnerType);
    }

    //EC.UEP.5
    @Test
    public void uploadEventPictureNullFile() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean fileIsEmpty = false;
        boolean fileIsNull = true;
        String fileName = "testFile1234.jpg";
        long eventId = 6l;
        String requestPath = String.format("/events/%d/event_picture", eventId);
        boolean eventExists = true;
        boolean sessionUserHasAuth = true;
        Class eventOwnerType = User.class;
        Consumer<ResultActions> responseHandler = ra -> {
            try {
                ra.andExpect(status().isBadRequest());
            } catch (Exception e) {e.printStackTrace();}
        };
        uploadEventPictureBase(responseHandler, jwt, fileIsEmpty, fileIsNull, fileName, eventId, requestPath, eventExists, sessionUserHasAuth, eventOwnerType);
    }

    //EC.UEP.6
    @Test
    public void uploadGroupEventPicture() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean fileIsEmpty = false;
        boolean fileIsNull = false;
        String fileName = "testFile1234.jpg";
        long eventId = 6l;
        String requestPath = String.format("/events/%d/event_picture", eventId);
        boolean eventExists = true;
        boolean sessionUserHasAuth = true;
        Class eventOwnerType = Group.class;
        Consumer<ResultActions> responseHandler = ra -> {
            try {
                ra.andExpect(status().isOk()).andExpect(jsonPath("$.event.profilePictureUri").value(fileName));
            } catch (Exception e) {e.printStackTrace();}
        };
        uploadEventPictureBase(responseHandler, jwt, fileIsEmpty, fileIsNull, fileName, eventId, requestPath, eventExists, sessionUserHasAuth, eventOwnerType);
    }
}
