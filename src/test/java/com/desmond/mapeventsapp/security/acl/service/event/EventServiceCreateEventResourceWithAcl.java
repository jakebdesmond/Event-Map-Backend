package com.desmond.mapeventsapp.security.acl.service.event;

import com.desmond.mapeventsapp.persistence.entity.*;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class EventServiceCreateEventResourceWithAcl extends EventServiceAclTest
{
    private void createEventResourceWithAclBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate)
    {
        User user = createUserAndSave(USERNAME);
        Event event = permissionOrPublicBase(permissionOnTarget, permissionOnParent, eventIsPrivate, user);
        eventService.createEventResourceWithAcl(event, user);
    }

    //ESA.CERWA.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void createEventResourceWithAcl()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        createEventResourceWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.CERWA.2
    @Test()
    @WithMockUser(USERNAME)
    public void createEventResourceWithAclEventIsPublic()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = false;
        createEventResourceWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.CERWA.3
    @Test()
    @WithMockUser(USERNAME)
    public void createEventResourceWithAclUserHasReadOnParent()
    {
        Permission permissionOnParent = BasePermission.READ;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        createEventResourceWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.CERWA.4
    @Test()
    @WithMockUser(USERNAME)
    public void createEventResourceWithAclUserHasReadOnTarget()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = BasePermission.READ;
        boolean eventIsPrivate = true;
        createEventResourceWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.CERWA.5
    @Test()
    @WithMockUser(USERNAME)
    public void createEventResourceWithAclUserHasAdminOnParent()
    {
        Permission permissionOnParent = BasePermission.ADMINISTRATION;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        createEventResourceWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }
}
