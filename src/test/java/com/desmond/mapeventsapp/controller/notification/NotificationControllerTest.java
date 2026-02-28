package com.desmond.mapeventsapp.controller.notification;

import com.desmond.mapeventsapp.controller.ControllerTestBase;
import com.desmond.mapeventsapp.controller.NotificationController;
import com.desmond.mapeventsapp.controller.helpers.UserMockHelper;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.dto.NotificationDto;
import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.NotificationService;
import com.desmond.mapeventsapp.service.UserService;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.hateoas.Resources;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
public class NotificationControllerTest extends ControllerTestBase
{
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private UserService userService;

    private void findUserNotificationsBase(String uri, String username, String jwt, boolean userHasAuth, boolean userExists, int eStatus, int eNotificationCount) throws Exception
    {
        long userId = 3l;
        long notificationId = 2l;
        User user = UserMockHelper.createSessionUserAndMock(userService, username, userId);
        List<Notification> notifications = new ArrayList<>();
        notifications.add(Notification.builder().id(notificationId).build());
        Mockito.when(notificationService.findUserNotifications(any(User.class))).thenReturn(notifications);
        if(userExists)
        {
            Mockito.when(userService.findUserByUsername(username)).thenReturn(user);
        }
        else
        {
            Mockito.when(userService.findUserByUsername(username)).thenThrow(EntityNotFoundException.class);
        }
        if(userHasAuth)
        {
            Mockito.when(notificationService.createNotificationResourcesWithAcl(notifications)).thenReturn(new Resources<>(notifications));
        }
        else
        {
            Mockito.when(notificationService.createNotificationResourcesWithAcl(notifications)).thenThrow(AccessDeniedException.class);
        }
        //change when hateos returns empty list instead of nothing:
        Consumer<ResultActions> handleMockResponse = eNotificationCount > 0 ? ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.notificationList", hasSize(eNotificationCount)));
            }catch(Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.notificationList").doesNotExist());
            }catch(Exception e) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(get(uri).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().is(eStatus)));
    }

    //NC.FUN.1
    @Test
    public void findUserNotifications() throws Exception
    {
        String sessionUsername = "sessionUsername123";
        String jwt = MockMVCHelper.nonExpiredJwt(sessionUsername);
        String username = "userEntity123";
        String uri = String.format("/notifications/%s", username);
        boolean userHasAuth = true;
        boolean userExists = true;
        int eStatus = 200;
        int eNotificationsCount = 1;
        findUserNotificationsBase(uri, username, jwt, userHasAuth, userExists, eStatus, eNotificationsCount);
    }

    //NC.FUN.2
    @Test
    public void findUserNotificationsUserDoesNotExist() throws Exception
    {
        String sessionUsername = "sessionUsername123";
        String jwt = MockMVCHelper.nonExpiredJwt(sessionUsername);
        String username = "userEntity123";
        String uri = String.format("/notifications/%s", username);
        boolean userHasAuth = true;
        boolean userExists = false;
        int eStatus = 404;
        int eNotificationsCount = 0;
        findUserNotificationsBase(uri, username, jwt, userHasAuth, userExists, eStatus, eNotificationsCount);
    }

    //NC.FUN.3
    @Test
    public void findUserNotificationsSessionUserUnauthorized() throws Exception
    {
        String sessionUsername = "sessionUsername123";
        String jwt = MockMVCHelper.nonExpiredJwt(sessionUsername);
        String username = "userEntity123";
        String uri = String.format("/notifications/%s", username);
        boolean userHasAuth = false;
        boolean userExists = true;
        int eStatus = 403;
        int eNotificationsCount = 0;
        findUserNotificationsBase(uri, username, jwt, userHasAuth, userExists, eStatus, eNotificationsCount);
    }

    //NC.FUN.4
    @Test
    public void findUserNotificationsUsernameNull() throws Exception
    {
        String sessionUsername = "sessionUsername123";
        String jwt = MockMVCHelper.nonExpiredJwt(sessionUsername);
        String username = "userEntity123";
        String uri = String.format("/notifications/null");
        boolean userHasAuth = true;
        boolean userExists = true;
        int eStatus = 400;
        int eNotificationsCount = 0;
        findUserNotificationsBase(uri, username, jwt, userHasAuth, userExists, eStatus, eNotificationsCount);
    }

    //NC.FUN.5
    @Test
    public void findUserNotificationsJwtIsNull() throws Exception
    {
        String jwt = null;
        String username = "userEntity123";
        String uri = String.format("/notifications/%s", username);
        boolean userHasAuth = true;
        boolean userExists = true;
        int eStatus = 401;
        int eNotificationsCount = 0;
        findUserNotificationsBase(uri, username, jwt, userHasAuth, userExists, eStatus, eNotificationsCount);
    }

    @Data
    @AllArgsConstructor
    private class Result
    {
        Notification notification;
        ResultActions resultActions;
    }

    private void mockNotificationServiceFindById(Notification notification, long id, boolean exists)
    {
        if(exists)
        {
            Mockito.when(notificationService.findById(id)).thenReturn(notification);
        }
        else
        {
            Mockito.when(notificationService.findById(id)).thenThrow(EntityNotFoundException.class);
        }
    }

    private Result setupDeleteNotification(String uri, long notificationId, boolean userHasAuth, boolean notificationExists) throws Exception
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        long userId = 3l;
        UserMockHelper.createSessionUserAndMock(userService, username, userId);
        Notification notification = Notification.builder().id(notificationId).build();
        mockNotificationServiceFindById(notification, notificationId, notificationExists);
        if(!userHasAuth)
        {
            Mockito.doThrow(AccessDeniedException.class).when(notificationService).deleteNotification(any(Notification.class));
        }

        ResultActions result = mockMvc.perform(delete(uri)
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .contentType(MediaType.APPLICATION_JSON_VALUE));
        return new Result(notification, result);
    }

    /**
     * State vars:
     * notificationId: valid
     * requestingUser.hasAuth: true
     * notification.exists: true
     */
    @Test
    public void deleteNotification() throws Exception
    {
        int notificationId = 1;
        String uri = String.format("/notifications/%s", notificationId);
        boolean userHasAuth = true;
        boolean notificationExists = true;
        Result result = setupDeleteNotification(uri, notificationId, userHasAuth, notificationExists);
        result.getResultActions().andExpect(status().isOk());
        Mockito.verify(notificationService).deleteNotification(result.getNotification());
    }

    /**
     * State vars:
     * notificationId: valid
     * requestingUser.hasAuth: -
     * notification.exists: false
     */
    @Test()
    public void deleteNotificationNotificationDoesNotExist() throws Exception
    {
        int notificationId = 1;
        String uri = String.format("/notifications/%s", notificationId);
        boolean userHasAuth = true;
        boolean notificationExists = false;
        Result result = setupDeleteNotification(uri, notificationId, userHasAuth, notificationExists);
        result.getResultActions().andExpect(status().isNotFound());
    }

    /**
     * State vars:
     * notificationId: valid
     * requestingUser.hasAuth: -
     * notification.exists: false
     */
    @Test()
    public void deleteNotificationUserUnauthorized() throws Exception
    {
        int notificationId = 1;
        String uri = String.format("/notifications/%s", notificationId);
        boolean userHasAuth = false;
        boolean notificationExists = true;
        Result result = setupDeleteNotification(uri, notificationId, userHasAuth, notificationExists);
        result.getResultActions().andExpect(status().isForbidden());
        Mockito.verify(notificationService).deleteNotification(result.getNotification());
    }

    /**
     * State vars:
     * notificationId: valid
     * requestingUser.hasAuth: -
     * notification.exists: false
     */
    @Test()
    public void deleteNotificationBadNotificationId() throws Exception
    {
        int notificationId = 1;
        String uri = "/notifications/null";
        boolean userHasAuth = false;
        boolean notificationExists = true;
        Result result = setupDeleteNotification(uri, notificationId, userHasAuth, notificationExists);
        result.getResultActions().andExpect(status().isBadRequest());
    }

    private void patchNotificationBase(String uri, long notificationId, String username, boolean dtoIsValid, boolean userHasAuth,
                                       boolean notificationExists, int eStatus, boolean eNotificationReturned) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        long userId = 3l;
        UserMockHelper.createSessionUserAndMock(userService, username, userId);
        Notification notification = Notification.builder().id(notificationId).build();
        NotificationDto dto = dtoIsValid ? new NotificationDto(notificationId, "message", false) : new NotificationDto(notificationId, "", false);

        mockNotificationServiceFindById(notification, notificationId, notificationExists);
        if(userHasAuth)
        {
            Mockito.when(notificationService.patchNotification(any(Notification.class), any(NotificationDto.class))).thenReturn(notification);
        }
        else
        {
            Mockito.when(notificationService.patchNotification(any(Notification.class), any(NotificationDto.class))).thenThrow(AccessDeniedException.class);
        }

        Consumer<ResultActions> handleMockResponse = eNotificationReturned ? ra -> {
            try {
                ra.andExpect(jsonPath("$.id").value(notificationId));
            }catch(Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$.id").doesNotExist());
            }catch(Exception e) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(patch(uri)
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .content(MockMVCHelper.asJsonString(dto))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is(eStatus)));
    }

    //NC.PN.1
    @Test
    public void patchNotification() throws Exception
    {
        String username = "testUser123";
        long notificationId = 2l;
        String uri = String.format("/notifications/%s", notificationId);
        boolean dtoIsValid = true;
        boolean userHasAuth = true;
        boolean notificationExists = true;
        int eStatus = 200;
        boolean eNotificationReturned = true;
        patchNotificationBase(uri, notificationId, username, dtoIsValid, userHasAuth, notificationExists, eStatus, eNotificationReturned);
    }

    //NC.PN.2
    @Test
    public void patchNotificationDtoIsInvalid() throws Exception
    {
        String username = "testUser123";
        long notificationId = 2l;
        String uri = String.format("/notifications/%s", notificationId);
        boolean dtoIsValid = false;
        boolean userHasAuth = true;
        boolean notificationExists = true;
        int eStatus = 400;
        boolean eNotificationReturned = false;
        patchNotificationBase(uri, notificationId, username, dtoIsValid, userHasAuth, notificationExists, eStatus, eNotificationReturned);
    }

    //NC.PN.3
    @Test
    public void patchNotificationNotificationDoesNotExist() throws Exception
    {
        String username = "testUser123";
        long notificationId = 2l;
        String uri = String.format("/notifications/%s", notificationId);
        boolean dtoIsValid = true;
        boolean userHasAuth = true;
        boolean notificationExists = false;
        int eStatus = 404;
        boolean eNotificationReturned = false;
        patchNotificationBase(uri, notificationId, username, dtoIsValid, userHasAuth, notificationExists, eStatus, eNotificationReturned);
    }

    //NC.PN.4
    @Test
    public void patchNotificationSessionUserUnauthorized() throws Exception
    {
        String username = "testUser123";
        long notificationId = 2l;
        String uri = String.format("/notifications/%s", notificationId);
        boolean dtoIsValid = true;
        boolean userHasAuth = false;
        boolean notificationExists = true;
        int eStatus = 403;
        boolean eNotificationReturned = false;
        patchNotificationBase(uri, notificationId, username, dtoIsValid, userHasAuth, notificationExists, eStatus, eNotificationReturned);
    }

    //NC.PN.5
    @Test
    public void patchNotificationNotificationIdIsNull() throws Exception
    {
        String username = "testUser123";
        long notificationId = 2l;
        String uri = String.format("/notifications/null");
        boolean dtoIsValid = true;
        boolean userHasAuth = true;
        boolean notificationExists = true;
        int eStatus = 400;
        boolean eNotificationReturned = false;
        patchNotificationBase(uri, notificationId, username, dtoIsValid, userHasAuth, notificationExists, eStatus, eNotificationReturned);
    }
}
