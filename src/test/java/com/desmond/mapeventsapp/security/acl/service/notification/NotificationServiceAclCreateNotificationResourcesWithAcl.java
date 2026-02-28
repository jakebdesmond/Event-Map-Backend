package com.desmond.mapeventsapp.security.acl.service.notification;

import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.hateoas.Resources;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class NotificationServiceAclCreateNotificationResourcesWithAcl extends NotificationServiceAcl
{
    private void createNotificationResourcesWithAclBase(int notificationsCount, int authorizedNotificationsCount)
    {
        User sessionUser = createUserAndSave(USERNAME);
        List<Notification> allNotifications = new ArrayList<>();
        int authorizedNotificationsCountRemaining = authorizedNotificationsCount;
        for(int i = 0; i < notificationsCount; i++, authorizedNotificationsCountRemaining--)
        {
            Permission permission = authorizedNotificationsCountRemaining > 0 ? BasePermission.READ : null;
            Notification notification = createNotificationAndSave(sessionUser, permission);
            allNotifications.add(notification);
        }
        Resources<Notification> authorizedNotifications = notificationService.createNotificationResourcesWithAcl(allNotifications);
        assertEquals(authorizedNotificationsCount, authorizedNotifications.getContent().size());
    }

    //NSA.CNRWA.1
    @Test
    @WithMockUser(USERNAME)
    public void createNotificationResourcesWithAcl()
    {
        int notificationsCount = 1;
        int authorizedNotificationsCount = 0;
        createNotificationResourcesWithAclBase(notificationsCount, authorizedNotificationsCount);
    }

    //NSA.CNRWA.2
    @Test
    @WithMockUser(USERNAME)
    public void createNotificationResourcesWithAclOneAuthorized()
    {
        int notificationsCount = 1;
        int authorizedNotificationsCount = 1;
        createNotificationResourcesWithAclBase(notificationsCount, authorizedNotificationsCount);
    }

    //NSA.CNRWA.3
    @Test
    @WithMockUser(USERNAME)
    public void createNotificationResourcesWithAclTwoTotalOneAuthorized()
    {
        int notificationsCount = 2;
        int authorizedNotificationsCount = 1;
        createNotificationResourcesWithAclBase(notificationsCount, authorizedNotificationsCount);
    }

    //NSA.CNRWA.4
    @Test
    @WithMockUser(USERNAME)
    public void createNotificationResourcesWithAclTwoTotalTwoAuthorized()
    {
        int notificationsCount = 2;
        int authorizedNotificationsCount = 2;
        createNotificationResourcesWithAclBase(notificationsCount, authorizedNotificationsCount);
    }
}
