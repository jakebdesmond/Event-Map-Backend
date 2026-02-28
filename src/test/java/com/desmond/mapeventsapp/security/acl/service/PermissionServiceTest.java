package com.desmond.mapeventsapp.security.acl.service;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.IEntity;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.security.PermissionService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.*;

//Testing all acl-secured methods
@RunWith(SpringRunner.class)
//@SpringBootTest starts up a full Spring Context for testing
@SpringBootTest
//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@ActiveProfiles("integration-testing")
public class PermissionServiceTest
{
    static final String mockUsername1 = "testUser123";
    static final String mockUsername2 = "testUser456";

    @Autowired
    private PermissionService permissionService;

    //when an acl is created, the currently authenticated user gets assigned as the owner of the acl
    @Test
    public void addPermissionForUserToNewAcl()
    {
        //set authentication that will be used as the owner:
        Authentication auth1 = new TestingAuthenticationToken(mockUsername1, "ignored", "ROLE_USER");
        auth1.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(auth1);

        IEntity entityM = Mockito.mock(Group.class);
        Mockito.when(entityM.getId()).thenReturn(5l);
        Permission permission1 = BasePermission.READ;
        //test adding a permission when acl does not yet exist
        permissionService.addPermissionForUser(entityM, permission1, mockUsername1);
        boolean hasExpectedAce1 = permissionService.aclContainsAceForUser(entityM, permission1, mockUsername1);
        assertTrue(hasExpectedAce1);

        //test what happens if we add the same permission twice
        permissionService.addPermissionForUser(entityM, permission1, mockUsername1);

        Permission permission2 = BasePermission.CREATE;
        //test adding new permission for existing user on existing acl
        permissionService.addPermissionForUser(entityM, permission2, mockUsername1);
        boolean hasExpectedAce2 = false;
        while(!hasExpectedAce2) {
            hasExpectedAce2 = permissionService.aclContainsAceForUser(entityM, permission2, mockUsername1);
        }
        assertTrue(hasExpectedAce2);

        //set authentication for another user who is trying to add an ace
        Authentication auth2 = new TestingAuthenticationToken(mockUsername2, "ignored", "ROLE_USER");
        auth2.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(auth2);
        permissionService.addPermissionForUser(entityM, permission1, mockUsername2);
        boolean hasExpectedAce3 = false;
        while(!hasExpectedAce3) {
            hasExpectedAce3 = permissionService.aclContainsAceForUser(entityM, permission1, mockUsername2);
        }
        assertTrue(hasExpectedAce3);
    }

    private void removeAllPermissionsForUserBase(int userPermissionsCount)
    {
        String username1 = "testUser123";
        String username2 = "testUser456";
        IEntity entityM = Mockito.mock(Group.class);
        Mockito.when(entityM.getId()).thenReturn(5l);

        Permission permission1 = BasePermission.READ;
        permissionService.addPermissionForUser(entityM, permission1, username2);
        assertTrue(permissionService.aclContainsAceForUser(entityM, permission1, username2));
        if(userPermissionsCount > 0)
        {
            permissionService.addPermissionForUser(entityM, permission1, username1);
            assertTrue(permissionService.aclContainsAceForUser(entityM, permission1, username1));
        }

        Permission permission2 = BasePermission.CREATE;
        permissionService.addPermissionForUser(entityM, permission2, username2);
        assertTrue(permissionService.aclContainsAceForUser(entityM, permission2, username2));
        if(userPermissionsCount > 1)
        {
            permissionService.addPermissionForUser(entityM, permission2, username1);
            assertTrue(permissionService.aclContainsAceForUser(entityM, permission2, username1));
        }

        Permission permission3 = BasePermission.DELETE;
        permissionService.addPermissionForUser(entityM, permission3, username2);
        assertTrue(permissionService.aclContainsAceForUser(entityM, permission3, username2));

        permissionService.removeAllPermissionsForUser(entityM, username1);
        assertFalse(permissionService.aclContainsAceForUser(entityM, permission1, username1));
        assertFalse(permissionService.aclContainsAceForUser(entityM, permission2, username1));

        permissionService.removeAllPermissionsForUser(entityM, username2);
        assertFalse(permissionService.aclContainsAceForUser(entityM, permission1, username2));
        assertFalse(permissionService.aclContainsAceForUser(entityM, permission2, username2));
        assertFalse(permissionService.aclContainsAceForUser(entityM, permission3, username2));
    }

    @Test
    @WithAnonymousUser
    public void removeAllPermissionsForUser()
    {
        int userPermissionsCount = 0;
        removeAllPermissionsForUserBase(userPermissionsCount);
    }

    @Test
    @WithAnonymousUser
    public void removeAllPermissionsForUserPermissionCountIs1()
    {
        int userPermissionsCount = 1;
        removeAllPermissionsForUserBase(userPermissionsCount);
    }

    @Test
    @WithAnonymousUser
    public void removeAllPermissionsForUserPermissionCountIs2()
    {
        int userPermissionsCount = 2;
        removeAllPermissionsForUserBase(userPermissionsCount);
    }

    @Test
    @WithAnonymousUser
    public void aclContainsAceForUserAclHasParent()
    {
        String username = "testUser123";
        IEntity groupM = Mockito.mock(Group.class);
        Mockito.when(groupM.getId()).thenReturn(5l);
        Permission permission1 = BasePermission.READ;
        //test adding a permission when acl does not yet exist
        permissionService.addPermissionForUser(groupM, permission1, username);
        IEntity messageBoardM = Mockito.mock(MessageBoard.class);
        assertFalse(permissionService.aclContainsAceForUser(messageBoardM, permission1, username));
        permissionService.addParentAclForEntity(messageBoardM, groupM);
        assertTrue(permissionService.aclContainsAceForUser(messageBoardM, permission1, username));
    }
}
