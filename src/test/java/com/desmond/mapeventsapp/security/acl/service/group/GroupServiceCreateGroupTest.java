package com.desmond.mapeventsapp.security.acl.service.group;

import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class GroupServiceCreateGroupTest extends GroupServiceAclTest
{
    private static final String USERNAME = "testUser123";

    private void createGroupBase()
    {
        User user = createUserAndSave(USERNAME);
        GroupDto groupDto = GroupGenerator.createGroupDto();
        groupService.createGroupWithAuthentication(groupDto, user);
    }

    //GSA.CG.1
    @Test
    @WithMockUser(username = USERNAME)
    public void createGroup()
    {
        createGroupBase();
    }

    //GSA.CG.2
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void createGroupUnauthenticated()
    {
        createGroupBase();
    }
}
