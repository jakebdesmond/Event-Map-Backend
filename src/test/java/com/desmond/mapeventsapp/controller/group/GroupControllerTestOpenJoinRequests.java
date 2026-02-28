package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupJoinRequest;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestOpenJoinRequests extends GroupControllerTestBase
{
    private static String USERNAME = "testUser123";

    private void openJoinRequestsBase(String uri, boolean userIsAuthorized, boolean groupExists, long groupId, boolean ojrsNotNull, int ojrsCount, int eStatus, int eOjrsCount) throws Exception
    {
        Group mGroup = Mockito.mock(Group.class);
        Mockito.when(mGroup.getId()).thenReturn(groupId);
        List<GroupJoinRequest> ojrs = new ArrayList<>();
        for(int i = 0; i < ojrsCount; i++)
        {
            ojrs.add(new GroupJoinRequest());
        }
        if(ojrsNotNull)
        {
            Mockito.when(mGroup.getOpenJoinRequests()).thenReturn(ojrs);
        }
        mockFindById(mGroup, groupId, groupExists);
        if(userIsAuthorized)
        {
            if(ojrsNotNull)
            {
                Mockito.when(groupService.findGroupJoinRequestsWithAcl(mGroup)).thenReturn(ojrs);   
            }
        }
        else
        {
            Mockito.when(groupService.findGroupJoinRequestsWithAcl(mGroup)).thenThrow(AccessDeniedException.class);
        }
        Consumer<ResultActions> handleMockResponse = eStatus == 200 && eOjrsCount > 0 ? ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.groupJoinRequestList", hasSize(eOjrsCount)));
            } catch (Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$._embedded.groupJoinRequestList").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(get(uri).headers(MockMVCHelper.buildHeaders(MockMVCHelper.nonExpiredJwt(USERNAME))))
            .andExpect(status().is(eStatus)));
    }

    @Test
    //GC.OJR.1
    public void openJoinRequests() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/open_join_requests", groupId);
        boolean userIsAuthorized = true;
        boolean groupExists = true;
        boolean ojrsNotNull = true;
        int ojrsCount = 1;
        int eStatus = 200;
        int eOjrsCount = 1;
        openJoinRequestsBase(uri, userIsAuthorized, groupExists, groupId, ojrsNotNull, ojrsCount, eStatus, eOjrsCount);
    }

    @Test
    //GC.OJR.2
    public void openJoinRequestsZeroCount() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/open_join_requests", groupId);
        boolean userIsAuthorized = true;
        boolean groupExists = true;
        boolean ojrsNotNull = true;
        int ojrsCount = 0;
        int eStatus = 200;
        int eOjrsCount = 0;
        openJoinRequestsBase(uri, userIsAuthorized, groupExists, groupId, ojrsNotNull, ojrsCount, eStatus, eOjrsCount);
    }

    @Test
    //GC.OJR.3
    public void openJoinRequestsListIsNull() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/open_join_requests", groupId);
        boolean userIsAuthorized = true;
        boolean groupExists = true;
        boolean ojrsNotNull = false;
        int ojrsCount = 0;
        int eStatus = 200;
        int eOjrsCount = 0;
        openJoinRequestsBase(uri, userIsAuthorized, groupExists, groupId, ojrsNotNull, ojrsCount, eStatus, eOjrsCount);
    }

    @Test
    //GC.OJR.4
    public void openJoinRequestsGroupDoesNotExist() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/open_join_requests", groupId);
        boolean userIsAuthorized = true;
        boolean groupExists = false;
        boolean ojrsNotNull = true;
        int ojrsCount = 0;
        int eStatus = 404;
        int eOjrsCount = 0;
        openJoinRequestsBase(uri, userIsAuthorized, groupExists, groupId, ojrsNotNull, ojrsCount, eStatus, eOjrsCount);
    }

    @Test
    //GC.OJR.5
    public void openJoinRequestsGroupIdIsNull() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/null/open_join_requests", groupId);
        boolean userIsAuthorized = true;
        boolean groupExists = true;
        boolean ojrsNotNull = true;
        int ojrsCount = 0;
        int eStatus = 400;
        int eOjrsCount = 0;
        openJoinRequestsBase(uri, userIsAuthorized, groupExists, groupId, ojrsNotNull, ojrsCount, eStatus, eOjrsCount);
    }

    @Test
    //GC.OJR.6
    public void openJoinRequestsUserIsNotAuthorized() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/open_join_requests", groupId);
        boolean userIsAuthorized = false;
        boolean groupExists = true;
        boolean ojrsNotNull = true;
        int ojrsCount = 1;
        int eStatus = 403;
        int eOjrsCount = 0;
        openJoinRequestsBase(uri, userIsAuthorized, groupExists, groupId, ojrsNotNull, ojrsCount, eStatus, eOjrsCount);
    }
}
