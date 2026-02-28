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
public class EventServiceAclAddUserAttending extends EventServiceAclTest
{
    private void addUserAttendingWithAclBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate)
    {
        User user = createUserAndSave(USERNAME);
        user.setEventsAttending(new ArrayList<>());
        Event event = permissionOrPublicBase(permissionOnTarget, permissionOnParent, eventIsPrivate, user);
        eventService.addUserAttendingEvent(user, event);
    }

    //ESA.AUA.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void addUserAttendingWithAcl()
    {
        Permission permissionOnTarget = null;
        Permission permissionOnParent = null;
        boolean eventIsPrivate = true;
        addUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.AUA.2
    @Test
    @WithMockUser(USERNAME)
    public void addUserAttendingWithAclEventIsPublic()
    {
        Permission permissionOnTarget = null;
        Permission permissionOnParent = null;
        boolean eventIsPrivate = false;
        addUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.AUA.3
    @Test()
    @WithMockUser(USERNAME)
    public void addUserAttendingWithAclUserHasReadOnParent()
    {
        Permission permissionOnTarget = null;
        Permission permissionOnParent = BasePermission.READ;
        boolean eventIsPrivate = true;
        addUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.AUA.4
    @Test
    @WithMockUser(USERNAME)
    public void addUserAttendingWithAclUserHasReadOnTarget()
    {
        Permission permissionOnTarget = BasePermission.READ;
        Permission permissionOnParent = null;
        boolean eventIsPrivate = false;
        addUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.AUA.5
    @Test
    @WithMockUser(USERNAME)
    public void addUserAttendingWithAclUserHasAdminOnParent()
    {
        Permission permissionOnTarget = null;
        Permission permissionOnParent = BasePermission.ADMINISTRATION;
        boolean eventIsPrivate = true;
        addUserAttendingWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }
}
