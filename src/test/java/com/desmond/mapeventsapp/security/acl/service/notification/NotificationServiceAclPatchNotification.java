package com.desmond.mapeventsapp.security.acl.service.notification;

import com.desmond.mapeventsapp.helpers.NotificationGenerator;
import com.desmond.mapeventsapp.persistence.dto.NotificationDto;
import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class NotificationServiceAclPatchNotification extends NotificationServiceAcl
{
    private void patchNotificationAclBase(Permission userPermission)
    {
        User sessionUser = createUserAndSave(USERNAME);
        Notification notification = createNotificationAndSave(sessionUser, userPermission);
        NotificationDto notificationDto = NotificationGenerator.generateDtoFromNotification(notification);
        notificationService.patchNotification(notification, notificationDto);
    }

    //NSA.PN.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void patchNotificationAcl()
    {
        Permission userPermission = null;
        patchNotificationAclBase(userPermission);
    }

    //NSA.PN.2
    @Test()
    @WithMockUser(USERNAME)
    public void patchNotificationAclUserHasWrite()
    {
        Permission userPermission = BasePermission.WRITE;
        patchNotificationAclBase(userPermission);
    }

    //NSA.PN.3
    @Test()
    @WithMockUser(USERNAME)
    public void patchNotificationAclUserHasAdmin()
    {
        Permission userPermission = BasePermission.ADMINISTRATION;
        patchNotificationAclBase(userPermission);
    }
}
