package com.desmond.mapeventsapp.security.acl.service.event;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class EventServiceAclRemoveUserAttending extends EventServiceAclTest
{
    private void removeUserAttendingWithAclBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate)
    {
        User user = createUserAndSave(USERNAME);
        user.setEventsAttending(new ArrayList<>());
        Event event = permissionOrPublicBase(permissionOnTarget, permissionOnParent, eventIsPrivate, user);
        eventService.removeUserAttendingEvent(user, event);
    }

    //ESA.RUAWA.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void removeUserAttendingWithAcl()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        removeUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.RUAWA.2
    @Test()
    @WithMockUser(USERNAME)
    public void removeUserAttendingWithAclEventIsPublic()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = false;
        removeUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.RUAWA.3
    @Test()
    @WithMockUser(USERNAME)
    public void removeUserAttendingWithAclUserHasReadOnParent()
    {
        Permission permissionOnParent = BasePermission.READ;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        removeUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.RUAWA.4
    @Test()
    @WithMockUser(USERNAME)
    public void removeUserAttendingWithAclUserHasReadOnTarget()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = BasePermission.READ;
        boolean eventIsPrivate = true;
        removeUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.RUAWA.5
    @Test()
    @WithMockUser(USERNAME)
    public void removeUserAttendingWithAclUserHasAdminOnParent()
    {
        Permission permissionOnParent = BasePermission.ADMINISTRATION;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        removeUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }
}
