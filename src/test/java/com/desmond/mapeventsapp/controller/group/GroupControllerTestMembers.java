package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupUser;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestMembers extends GroupControllerTestBase
{
    private static long TEST_USER_ID = 3l;

    //need to use GroupService.findGroupUsers method
    private void membersBase(boolean userHasAuth, String uri, long groupId, boolean groupIdHasMatch, boolean membersNotNull, int membersCount, int eStatus, boolean eMembersExists, int eMembersCount) throws Exception
    {
        Group group = new Group();
        group.setGroupName("testGroup123");
        group.setId(groupId);
        List<GroupUser> members = new ArrayList<>();
        for(int i = 0; i < membersCount; i++)
        {
            members.add(new GroupUser());
        }
        if(eMembersExists)
        {
            group.setMembers(members);
        }
        mockFindById(group, groupId, groupIdHasMatch);
        if(userHasAuth)
        {
            Mockito.when(groupService.findAllGroupMembersWithAcl(any(Group.class))).thenReturn(membersNotNull ? members : null);
        }
        else
        {
            Mockito.when(groupService.findAllGroupMembersWithAcl(any(Group.class))).thenThrow(AccessDeniedException.class);
        }
        Consumer<ResultActions> handleMockResponse = membersNotNull && eMembersCount > 0 ? ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.groupUserList", hasSize(eMembersCount)));
            } catch (Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.groupUserList").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(get(uri))
                .andExpect(status().is(eStatus)));
    }

    //GC.M.1
    @Test
    @WithAnonymousUser
    public void members() throws Exception
    {
        boolean userHasAuth = true;
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupIdHasMatch = true;
        boolean membersNotNull = true;
        int membersCount = 1;
        int eStatus = 200;
        boolean eMembersExists = true;
        int eMembersCount = 1;
        membersBase(userHasAuth, uri, groupId, groupIdHasMatch, membersNotNull, membersCount, eStatus, eMembersExists, eMembersCount);
    }

    //GC.M.2
    @Test
    @WithAnonymousUser
    public void membersMemberCountZero() throws Exception
    {
        boolean userHasAuth = true;
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupIdHasMatch = true;
        boolean membersNotNull = true;
        int membersCount = 0;
        int eStatus = 200;
        boolean eMembersExists = true;
        int eMembersCount = 0;
        membersBase(userHasAuth, uri, groupId, groupIdHasMatch, membersNotNull, membersCount, eStatus, eMembersExists, eMembersCount);
    }

    //GC.M.3
    @Test
    @WithAnonymousUser
    public void membersMembersIsNull() throws Exception
    {
        boolean userHasAuth = true;
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupIdHasMatch = true;
        boolean membersNotNull = false;
        int membersCount = 1;
        int eStatus = 200;
        boolean eMembersExists = false;
        int eMembersCount = 0;
        membersBase(userHasAuth, uri, groupId, groupIdHasMatch, membersNotNull, membersCount, eStatus, eMembersExists, eMembersCount);
    }

    //GC.M.4
    @Test
    @WithAnonymousUser
    public void membersGroupIdHasNoMatch() throws Exception
    {
        boolean userHasAuth = true;
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupIdHasMatch = false;
        boolean membersNotNull = true;
        int membersCount = 1;
        int eStatus = 404;
        boolean eMembersExists = false;
        int eMembersCount = 0;
        membersBase(userHasAuth, uri, groupId, groupIdHasMatch, membersNotNull, membersCount, eStatus, eMembersExists, eMembersCount);
    }

    //GC.M.5
    @Test
    @WithAnonymousUser
    public void membersGroupIdIsBlank() throws Exception
    {
        boolean userHasAuth = true;
        long groupId = 1l;
        String uri = String.format("/groups//members");
        boolean groupIdHasMatch = true;
        boolean membersNotNull = true;
        int membersCount = 1;
        int eStatus = 400;
        boolean eMembersExists = false;
        int eMembersCount = 0;
        membersBase(userHasAuth, uri, groupId, groupIdHasMatch, membersNotNull, membersCount, eStatus, eMembersExists, eMembersCount);
    }

    //GC.M.6
    @Test
    public void membersGroupIdIsNull() throws Exception
    {
        boolean userHasAuth = true;
        long groupId = 1l;
        String uri = String.format("/groups/null/members");
        boolean groupIdHasMatch = true;
        boolean membersNotNull = true;
        int membersCount = 1;
        int eStatus = 400;
        boolean eMembersExists = false;
        int eMembersCount = 0;
        membersBase(userHasAuth, uri, groupId, groupIdHasMatch, membersNotNull, membersCount, eStatus, eMembersExists, eMembersCount);
    }

    //GC.M.7
    @Test
    @WithAnonymousUser
    public void membersUserDoesNotHaveAutho() throws Exception
    {
        boolean userHasAuth = false;
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupIdHasMatch = true;
        boolean membersNotNull = true;
        int membersCount = 1;
        int eStatus = 403;
        boolean eMembersExists = false;
        int eMembersCount = 0;
        membersBase(userHasAuth, uri, groupId, groupIdHasMatch, membersNotNull, membersCount, eStatus, eMembersExists, eMembersCount);
    }
}
