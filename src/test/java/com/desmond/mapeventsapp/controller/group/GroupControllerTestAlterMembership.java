package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.GroupService;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestAlterMembership extends GroupControllerTestBase
{
    private static long TEST_USER_ID = 3l;
    private static GroupService.ChangeMembershipLevelOperations VALID_CHANGE_OPERATION = GroupService.ChangeMembershipLevelOperations.JOIN;

    private void alterMembershipBase(String uri, String username, boolean groupExists, long groupId, boolean changeOperationIsValid, int eStatus, boolean eGroupExists) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        User sessionUser = createSessionUserAndMock(username, TEST_USER_ID);
        Group group = new Group();
        group.setId(groupId);
        mockFindById(group, groupId, groupExists);

        Mockito.when(userService.findSessionUser()).thenReturn(sessionUser);
        Mockito.when(groupService.changeMembership(VALID_CHANGE_OPERATION, group, sessionUser)).thenReturn(group);
        if(eGroupExists)
        {
            Mockito.when(groupService.createGroupResourceWithAcl(any(), any())).thenReturn(new GroupResource(group, sessionUser));
        }
        Consumer<ResultActions> handleMockResponse = eGroupExists ? ra -> {
            try {
                ra.andExpect(jsonPath("$.group.id").value(groupId));
            } catch(Exception e ) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$.group.id").doesNotExist());
            } catch(Exception e ) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(post(uri)
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .content(MockMVCHelper.asJsonString(changeOperationIsValid ? VALID_CHANGE_OPERATION : "invalid123"))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is(eStatus)));
    }

    //GC.AM.1
    @Test
    public void alterMembership() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupExists = true;
        boolean changeOperationIsValid = true;
        int eStatus = 200;
        boolean eGroupExists = true;
        alterMembershipBase(uri, username, groupExists, groupId, changeOperationIsValid, eStatus, eGroupExists);
    }

    //GC.AM.2
    @Test
    public void alterMembershipChangeOperationInvalid() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupExists = true;
        boolean changeOperationIsValid = false;
        int eStatus = 400;
        boolean eGroupExists = false;
        alterMembershipBase(uri, username, groupExists, groupId, changeOperationIsValid, eStatus, eGroupExists);
    }

    //GC.AM.4
    @Test
    public void alterMembershipGroupDoesNotExist() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/%d/members", groupId);
        boolean groupExists = false;
        boolean changeOperationIsValid = true;
        int eStatus = 404;
        boolean eGroupExists = false;
        alterMembershipBase(uri, username, groupExists, groupId, changeOperationIsValid, eStatus, eGroupExists);
    }

    //GC.AM.5
    @Test
    public void alterMembershipGroupIdNull() throws Exception
    {
        String username = "testUser123";
        long groupId = 1l;
        String uri = String.format("/groups/null/members");
        boolean groupExists = true;
        boolean changeOperationIsValid = true;
        int eStatus = 400;
        boolean eGroupExists = false;
        alterMembershipBase(uri, username, groupExists, groupId, changeOperationIsValid, eStatus, eGroupExists);
    }
}
