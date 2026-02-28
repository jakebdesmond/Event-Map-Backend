package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.persistence.entity.Group;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestFindGroup extends GroupControllerTestBase
{
    private void findGroupBase(String uri, long groupId, boolean hasMatchingGroup, boolean sessionUserIsAuthorized, int eStatus, boolean groupReturned) throws Exception
    {
        Group group = new Group();
        group.setGroupName("testGroup123");
        group.setId(groupId);
        mockFindById(group, groupId, hasMatchingGroup);
        ResultMatcher groupMatcher = groupReturned ? jsonPath("$.group.groupName").value(group.getGroupName()) : jsonPath("$.group").doesNotExist();
        Mockito.when(groupService.createGroupResourceUnsecured(any(), any())).thenReturn(GroupResource.createGroupResourceUnsecured(group, null));
        if(sessionUserIsAuthorized)
        {
            Mockito.when(groupService.createGroupResourceWithAcl(any(), any())).thenReturn(GroupResource.createGroupResourceSecured(group, null));
        }
        else
        {
            Mockito.when(groupService.createGroupResourceWithAcl(any(), any())).thenThrow(AccessDeniedException.class);
        }
        mockMvc.perform(get(uri))
                .andExpect(status().is(eStatus))
                .andExpect(groupMatcher);
    }

    //GC.FG.1
    @Test
    @WithAnonymousUser
    public void findGroup() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d", groupId);
        boolean hasMatchingGroup = true;
        boolean sessionUserIsAuthorized = true;
        int eStatus = 200;
        boolean groupReturned = true;
        findGroupBase(uri, groupId, hasMatchingGroup, sessionUserIsAuthorized, eStatus, groupReturned);
    }

    //GC.FG.2
    @Test
    @WithAnonymousUser
    public void findGroupSessionUserIsUnauthorized() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d", groupId);
        boolean hasMatchingGroup = true;
        boolean sessionUserIsAuthorized = false;
        int eStatus = 200;
        boolean groupReturned = true;
        findGroupBase(uri, groupId, hasMatchingGroup, sessionUserIsAuthorized, eStatus, groupReturned);
    }

    //GC.FG.3
    @Test
    @WithAnonymousUser
    public void findGroupGroupIdDoesNotMatch() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d", groupId);
        boolean hasMatchingGroup = false;
        boolean sessionUserIsAuthorized = true;
        int eStatus = 404;
        boolean groupReturned = false;
        findGroupBase(uri, groupId, hasMatchingGroup, sessionUserIsAuthorized, eStatus, groupReturned);
    }

    //GC.FG.4
    @Test
    @WithAnonymousUser
    public void findGroupGroupIdIsNull() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/null");
        boolean hasMatchingGroup = true;
        boolean sessionUserIsAuthorized = true;
        int eStatus = 400;
        boolean groupReturned = false;
        findGroupBase(uri, groupId, hasMatchingGroup, sessionUserIsAuthorized, eStatus, groupReturned);
    }
}
