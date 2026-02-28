package com.desmond.mapeventsapp.security.acl.service.event;

import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static org.junit.Assert.assertNotNull;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class EventServiceAclGetters extends EventServiceAclTest
{
    private void aclGetterBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate, Function<Event, Object> function)
    {
        User user = createUserAndSave(USERNAME);
        user.setEventsAttending(new ArrayList<>());
        Event event = permissionOrPublicBase(permissionOnTarget, permissionOnParent, eventIsPrivate, user);
        function.apply(event);
    }

    private EventOwner getEventOwnerWithAclStub(Event event)
    {
        return eventService.getEventOwnerWithAcl(event);
    }

    private void getEventOwnerWithAclBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate)
    {
        aclGetterBase(permissionOnTarget, permissionOnParent, eventIsPrivate, (Event event) -> getEventOwnerWithAclStub(event));
    }

    //ESA.GEOWA.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void getEventOwnerWithAcl()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getEventOwnerWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GEOWA.2
    @Test()
    @WithMockUser(USERNAME)
    public void getEventOwnerWithAclEventIsPublic()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = false;
        getEventOwnerWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GEOWA.3
    @Test()
    @WithMockUser(USERNAME)
    public void getEventOwnerWithAclUserHasReadOnParent()
    {
        Permission permissionOnParent = BasePermission.READ;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getEventOwnerWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GEOWA.4
    @Test()
    @WithMockUser(USERNAME)
    public void getEventOwnerWithAclUserHasReadOnTarget()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = BasePermission.READ;
        boolean eventIsPrivate = true;
        getEventOwnerWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GEOWA.5
    @Test()
    @WithMockUser(USERNAME)
    public void getEventOwnerWithAclUserHasAdminOnParent()
    {
        Permission permissionOnParent = BasePermission.ADMINISTRATION;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getEventOwnerWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }
    
    private MessageBoard getMessageBoardWithAclStub(Event event)
    {
        return eventService.getEventMessageBoardWithAcl(event);
    }
    
    private void getMessageBoardWithAclBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate)
    {
        aclGetterBase(permissionOnTarget, permissionOnParent, eventIsPrivate, (Event event) -> getMessageBoardWithAclStub(event));
    }

    //ESA.GMBWA.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void getMessageBoardWithAcl()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getMessageBoardWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GMBWA.2
    @Test()
    @WithMockUser(USERNAME)
    public void getMessageBoardWithAclEventIsPublic()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = false;
        getMessageBoardWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GMBWA.3
    @Test()
    @WithMockUser(USERNAME)
    public void getMessageBoardWithAclUserHasReadOnParent()
    {
        Permission permissionOnParent = BasePermission.READ;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getMessageBoardWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GMBWA.4
    @Test()
    @WithMockUser(USERNAME)
    public void getMessageBoardWithAclUserHasReadOnTarget()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = BasePermission.READ;
        boolean eventIsPrivate = true;
        getMessageBoardWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GMBWA.5
    @Test()
    @WithMockUser(USERNAME)
    public void getMessageBoardWithAclUserHasAdminOnParent()
    {
        Permission permissionOnParent = BasePermission.ADMINISTRATION;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getMessageBoardWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    private List<User> getUsersAttendingEventWithAclStub(Event event)
    {
        return eventService.getAttendingUsersWithAcl(event);
    }

    private void getUsersAttendingEventWithAclBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate)
    {
        aclGetterBase(permissionOnTarget, permissionOnParent, eventIsPrivate, (Event event) -> getUsersAttendingEventWithAclStub(event));
    }

    //ESA.GUAWA.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void getUsersAttendingEventWithAcl()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getUsersAttendingEventWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GUAWA.2
    @Test()
    @WithMockUser(USERNAME)
    public void getUsersAttendingEventWithAclEventIsPublic()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = false;
        getUsersAttendingEventWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GUAWA.3
    @Test()
    @WithMockUser(USERNAME)
    public void getUsersAttendingEventWithAclUserHasReadOnParent()
    {
        Permission permissionOnParent = BasePermission.READ;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getUsersAttendingEventWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GUAWA.4
    @Test()
    @WithMockUser(USERNAME)
    public void getUsersAttendingEventWithAclUserHasReadOnTarget()
    {
        Permission permissionOnParent = null;
        Permission permissionOnTarget = BasePermission.READ;
        boolean eventIsPrivate = true;
        getUsersAttendingEventWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }

    //ESA.GUAWA.5
    @Test()
    @WithMockUser(USERNAME)
    public void getUsersAttendingEventWithAclUserHasAdminOnParent()
    {
        Permission permissionOnParent = BasePermission.ADMINISTRATION;
        Permission permissionOnTarget = null;
        boolean eventIsPrivate = true;
        getUsersAttendingEventWithAclBase(permissionOnTarget, permissionOnParent, eventIsPrivate);
    }
}
