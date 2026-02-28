package com.desmond.mapeventsapp.security.acl.service.group;

import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Function;

import static org.junit.Assert.assertNotNull;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class GroupServiceAclGetters extends GroupServiceAclTest
{
    private static final String USERNAME = "testUser123";

    private void aclGetterBase(Permission userPermission, boolean groupIsPrivate, Function<Group, Object> function)
    {
        User user = createUserAndSave(USERNAME);
        Group group = createGroupAndSave(null);
        group.setPrivacyPolicy(groupIsPrivate ? Group.PrivacyPolicies.PRIVATE : Group.PrivacyPolicies.PUBLIC);
        group.setMembers(new ArrayList<>());
        if(userPermission != null)
        {
            permissionService.addPermissionForUser(group, userPermission, user.getUsername());
        }
        Object object = function.apply(group);
        assertNotNull(object);
    }

    private void findAllGroupMembersBase(Permission userPermission, boolean groupIsPrivate)
    {
        aclGetterBase(userPermission, groupIsPrivate, (Group group) -> findAllGroupMembersWithAclStub(group));
    }

    //use stub so we don't have to create group first
    private Collection<GroupUser> findAllGroupMembersWithAclStub(Group group)
    {
        return groupService.findAllGroupMembersWithAcl(group);
    }

    //GSA.FAGM.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(username = USERNAME)
    public void findAllGroupMembers()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findAllGroupMembersBase(permission, groupIsPrivate);
    }

    //GSA.FAGM.2
    @Test()
    @WithMockUser(username = USERNAME)
    public void findAllGroupMembersGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findAllGroupMembersBase(permission, groupIsPrivate);
    }

    //GSA.FAGM.3
    @Test()
    @WithMockUser(username = USERNAME)
    public void findAllGroupMembersUserHasRead()
    {
        Permission permission = BasePermission.READ;
        boolean groupIsPrivate = true;
        findAllGroupMembersBase(permission, groupIsPrivate);
    }

    //GSA.FAGM.4
    @Test()
    @WithMockUser(username = USERNAME)
    public void findAllGroupMembersUserHasAdmin()
    {
        Permission permission = BasePermission.ADMINISTRATION;;
        boolean groupIsPrivate = true;
        findAllGroupMembersBase(permission, groupIsPrivate);
    }

    //GSA.FAGM.5
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void findAllGroupMembersUserIsAnonymous()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findAllGroupMembersBase(permission, groupIsPrivate);
    }

    //GSA.FAGM.6
    @Test()
    @WithAnonymousUser
    public void findAllGroupMembersUserIsAnonymousAndGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findAllGroupMembersBase(permission, groupIsPrivate);
    }

    private void findGroupMessageBoardWithAclBase(Permission userPermission, boolean groupIsPrivate)
    {
        aclGetterBase(userPermission, groupIsPrivate, (Group group) -> findGroupMessageBoardWithAclStub(group));
    }

    private MessageBoard findGroupMessageBoardWithAclStub(Group group)
    {
        return groupService.findGroupMessageBoardWithAcl(group);
    }

    //GSA.FGMB.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(username = USERNAME)
    public void findGroupMessageBoardWithAcl()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findGroupMessageBoardWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGMB.2
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupMessageBoardWithAclGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findGroupMessageBoardWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGMB.3
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupMessageBoardWithAclUserHasRead()
    {
        Permission permission = BasePermission.READ;
        boolean groupIsPrivate = true;
        findGroupMessageBoardWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGMB.4
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupMessageBoardWithAclUserHasAdmin()
    {
        Permission permission = BasePermission.ADMINISTRATION;;
        boolean groupIsPrivate = true;
        findGroupMessageBoardWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGMB.5
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void findGroupMessageBoardWithAclUserIsAnonymous()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findGroupMessageBoardWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGMB.6
    @Test()
    @WithAnonymousUser
    public void findGroupMessageBoardWithAclUserIsAnonymousAndGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findGroupMessageBoardWithAclBase(permission, groupIsPrivate);
    }

    private void findGroupOwnerWithAclBase(Permission userPermission, boolean groupIsPrivate)
    {
        aclGetterBase(userPermission, groupIsPrivate, (Group group) -> findGroupOwnerWithAclStub(group));
    }

    private User findGroupOwnerWithAclStub(Group group)
    {
        return groupService.findGroupOwnerWithAcl(group);
    }

    //GSA.FGO.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(username = USERNAME)
    public void findGroupOwnerWithAcl()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findGroupOwnerWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGO.2
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupOwnerWithAclGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findGroupOwnerWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGO.3
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupOwnerWithAclUserHasRead()
    {
        Permission permission = BasePermission.READ;
        boolean groupIsPrivate = true;
        findGroupOwnerWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGO.4
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupOwnerWithAclUserHasAdmin()
    {
        Permission permission = BasePermission.ADMINISTRATION;;
        boolean groupIsPrivate = true;
        findGroupOwnerWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGO.5
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void findGroupOwnerWithAclUserIsAnonymous()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findGroupOwnerWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGO.6
    @Test()
    @WithAnonymousUser
    public void findGroupOwnerWithAclUserIsAnonymousAndGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findGroupOwnerWithAclBase(permission, groupIsPrivate);
    }

    private void findGroupJoinRequestsWithAclBase(Permission userPermission, boolean groupIsPrivate)
    {
        aclGetterBase(userPermission, groupIsPrivate, (Group group) -> findGroupJoinRequestsWithAclStub(group));
    }

    private Collection<GroupJoinRequest> findGroupJoinRequestsWithAclStub(Group group)
    {
        return groupService.findGroupJoinRequestsWithAcl(group);
    }

    //GSA.FGJR.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(username = USERNAME)
    public void findGroupJoinRequestsWithAcl()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findGroupJoinRequestsWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGJR.2
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(username = USERNAME)
    public void findGroupJoinRequestsWithAclGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findGroupJoinRequestsWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGJR.3
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupJoinRequestsWithAclUserHasRead()
    {
        Permission permission = BasePermission.READ;
        boolean groupIsPrivate = true;
        findGroupJoinRequestsWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGJR.4
    @Test()
    @WithMockUser(username = USERNAME)
    public void findGroupJoinRequestsWithAclUserHasAdmin()
    {
        Permission permission = BasePermission.ADMINISTRATION;;
        boolean groupIsPrivate = true;
        findGroupJoinRequestsWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGJR.5
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void findGroupJoinRequestsWithAclUserIsAnonymous()
    {
        Permission permission = null;
        boolean groupIsPrivate = true;
        findGroupJoinRequestsWithAclBase(permission, groupIsPrivate);
    }

    //GSA.FGJR.6
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void findGroupJoinRequestsWithAclUserIsAnonymousAndGroupIsNotPrivate()
    {
        Permission permission = null;
        boolean groupIsPrivate = false;
        findGroupJoinRequestsWithAclBase(permission, groupIsPrivate);
    }
}
