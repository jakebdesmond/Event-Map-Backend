package com.desmond.mapeventsapp.security.acl.service.group;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupJoinRequest;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.GroupService;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class GroupServiceAclAlterMembershipRequest extends GroupServiceAclTest
{
    private static final String USERNAME = "testUser123";

    private void alterMembershipRequestBase(Permission permission)
    {
        User user = createUserAndSave(USERNAME);
        Group group = createGroupAndSave(null);
        GroupJoinRequest groupJoinRequest = createGroupJoinRequestAndSave(group, user);
        if(permission != null)
        {
            permissionService.addPermissionForUser(group, permission, user.getUsername());
        }
        groupService.alterMembershipRequestWithAcl(group, groupJoinRequest.getId(), GroupService.ChangeMembershipResponseOperations.APPROVE);
    }

    //GSA.AMR.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void alterMembershipRequest()
    {
        Permission permission = null;
        alterMembershipRequestBase(permission);
    }

    //GSA.AMR.2
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void alterMembershipRequestUserHasRead()
    {
        Permission permission = BasePermission.READ;
        alterMembershipRequestBase(permission);
    }

    //GSA.AMR.3
    @Test()
    @WithMockUser(USERNAME)
    public void alterMembershipRequestUserHasWrite()
    {
        Permission permission = BasePermission.WRITE;
        alterMembershipRequestBase(permission);
    }

    //GSA.AMR.4
    @Test()
    @WithMockUser(USERNAME)
    public void alterMembershipRequestUserHasAdmin()
    {
        Permission permission = BasePermission.ADMINISTRATION;
        alterMembershipRequestBase(permission);
    }

    //GSA.AMR.5
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void alterMembershipRequestUserHasNoAuthentication()
    {
        Permission permission = null;
        alterMembershipRequestBase(permission);
    }
}
