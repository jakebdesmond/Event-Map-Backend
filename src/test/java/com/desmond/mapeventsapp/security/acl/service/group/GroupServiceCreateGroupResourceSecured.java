package com.desmond.mapeventsapp.security.acl.service.group;

import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class GroupServiceCreateGroupResourceSecured extends GroupServiceAclTest
{
    private static final String USERNAME = "testUser123";

    private void createGroupResourceSecuredBase(String username, boolean groupIsPrivate, boolean userIsAuthorized)
    {
        User user = UserGenerator.generateValidUser(username, "password", "email@email.com", "role");
        userRepository.save(user);
        Group group = GroupGenerator.generateValidGroup(user, "testGroup123", "description", groupIsPrivate ? Group.PrivacyPolicies.PRIVATE : Group.PrivacyPolicies.PUBLIC);
        group.setMembers(new ArrayList<>());
        groupRepository.save(group);
        if(userIsAuthorized)
        {
            permissionService.addPermissionForUser(group, BasePermission.READ, user.getUsername());
        }
        groupService.createGroupResourceWithAcl(group, null);
    }

    //GSA.CGRS.1
    @Test
    @WithMockUser(USERNAME)
    public void createGroupResourceSecured()
    {
        boolean userIsAuthorized = true;
        boolean groupIsPrivate = true;
        createGroupResourceSecuredBase(USERNAME, groupIsPrivate, userIsAuthorized);
    }

    //GSA.CGRS.2
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void createGroupResourceSecuredUserHasNoAuth()
    {
        boolean userIsAuthorized = false;
        boolean groupIsPrivate = true;
        createGroupResourceSecuredBase(USERNAME, groupIsPrivate, userIsAuthorized);
    }

    //GSA.CGRS.3
    @Test
    @WithMockUser(USERNAME)
    public void createGroupResourceSecuredGroupIsPublic()
    {
        boolean userIsAuthorized = false;
        boolean groupIsPrivate = false;
        createGroupResourceSecuredBase(USERNAME, groupIsPrivate, userIsAuthorized);
    }
}
