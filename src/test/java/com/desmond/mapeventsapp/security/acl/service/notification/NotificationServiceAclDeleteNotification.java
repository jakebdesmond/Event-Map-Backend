package com.desmond.mapeventsapp.security.acl.service.notification;

import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import static org.junit.Assert.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class NotificationServiceAclDeleteNotification extends NotificationServiceAcl
{
    private Notification setupDeleteNotificationAcl(Permission userPermission)
    {
        User sessionUser = createUserAndSave(USERNAME);
        Notification notification = createNotificationAndSave(sessionUser, userPermission);
        return notification;
    }

    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void deleteNotificationUserHasNoPermission()
    {
        Permission userPermission = null;
        Notification nToDelete = setupDeleteNotificationAcl(userPermission);
        notificationService.deleteNotification(nToDelete);
        Notification nActual = notificationService.findById(nToDelete.getId());
        assertEquals(nToDelete, nActual);
    }

    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void deleteNotificationUserHasRead()
    {
        Permission userPermission = BasePermission.READ;
        Notification nToDelete = setupDeleteNotificationAcl(userPermission);
        notificationService.deleteNotification(nToDelete);
        Notification nActual = notificationService.findById(nToDelete.getId());
        assertEquals(nToDelete, nActual);
    }

    @Test()
    @WithMockUser(USERNAME)
    public void deleteNotificationUserHasWrite()
    {
        Permission userPermission = BasePermission.WRITE;
        Notification nToDelete = setupDeleteNotificationAcl(userPermission);
        notificationService.deleteNotification(nToDelete);
        Notification nActual = notificationService.findById(nToDelete.getId());
        assertNull(nActual);
    }

    @Test()
    @WithMockUser(USERNAME)
    public void deleteNotificationUserHasAdmin()
    {
        Permission userPermission = BasePermission.ADMINISTRATION;
        Notification nToDelete = setupDeleteNotificationAcl(userPermission);
        notificationService.deleteNotification(nToDelete);
        Notification nActual = notificationService.findById(nToDelete.getId());
        assertNull(nActual);
    }
}
