package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.service.GroupService;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestAlterMembershipRequest extends GroupControllerTestBase
{
    private static String USERNAME = "testUser123";
    private static long TEST_REQUEST_ID = 7l;
    private static GroupService.ChangeMembershipResponseOperations CHANGE_OPERATION = GroupService.ChangeMembershipResponseOperations.APPROVE;

    private void alterMembershipRequestBase(String uri, boolean requesterIsAuthenticated, boolean requesterIsAuthorized, boolean groupExists, long groupId, boolean changeOperationIsValid, boolean requestExists, int eStatus, boolean eGroupExists) throws Exception
    {
        Group group = new Group();
        group.setId(groupId);
        mockFindById(group, groupId, groupExists);

        if(requestExists)
        {
            if(requesterIsAuthorized)
            {
                Mockito.when(groupService.alterMembershipRequestWithAcl(group, TEST_REQUEST_ID, CHANGE_OPERATION)).thenReturn(group);
                Mockito.when(groupService.createGroupResourceWithAcl(any(), any())).thenReturn(new GroupResource(group, null));
            }
            else
            {
                Mockito.when(groupService.alterMembershipRequestWithAcl(group, TEST_REQUEST_ID, CHANGE_OPERATION)).thenThrow(AccessDeniedException.class);
            }
        }
        else
        {
            Mockito.when(groupService.alterMembershipRequestWithAcl(group, TEST_REQUEST_ID, CHANGE_OPERATION)).thenThrow(EntityNotFoundException.class);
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
                .headers(MockMVCHelper.buildHeaders(MockMVCHelper.nonExpiredJwt(requesterIsAuthenticated ? USERNAME : null)))
                .characterEncoding("utf-8")
                .content(MockMVCHelper.asJsonString(changeOperationIsValid ? CHANGE_OPERATION : "invalid123"))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is(eStatus)));
    }

    //GC.AMR.1
    @Test
    public void alterMembershipRequest() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/requests/%d", groupId, TEST_REQUEST_ID);
        boolean groupExists = true;
        boolean requesterIsAuthenticated = true;
        boolean requesterIsAuthorized = true;
        boolean changeOperationIsValid = true;
        boolean requestExists = true;
        int eStatus = 200;
        boolean eGroupExists = true;
        alterMembershipRequestBase(uri, requesterIsAuthenticated, requesterIsAuthorized, groupExists, groupId, changeOperationIsValid, requestExists, eStatus, eGroupExists);
    }

    //GC.AMR.2
    @Test
    public void alterMembershipRequestRequestDoesNotExist() throws Exception
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        long groupId = 1l;
        String uri = String.format("/groups/%d/requests/%d", groupId, TEST_REQUEST_ID);
        boolean groupExists = true;
        boolean requesterIsAuthenticated = true;
        boolean requesterIsAuthorized = true;
        boolean changeOperationIsValid = true;
        boolean requestExists = false;
        int eStatus = 404;
        boolean eGroupExists = false;
        alterMembershipRequestBase(uri, requesterIsAuthenticated, requesterIsAuthorized, groupExists, groupId, changeOperationIsValid, requestExists, eStatus, eGroupExists);
    }

    //GC.AMR.3
    @Test
    public void alterMembershipRequestChangeOperationInvalid() throws Exception
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        long groupId = 1l;
        String uri = String.format("/groups/%d/requests/%d", groupId, TEST_REQUEST_ID);
        boolean groupExists = true;
        boolean requesterIsAuthenticated = true;
        boolean requesterIsAuthorized = true;
        boolean changeOperationIsValid = false;
        boolean requestExists = true;
        int eStatus = 400;
        boolean eGroupExists = false;
        alterMembershipRequestBase(uri, requesterIsAuthenticated, requesterIsAuthorized, groupExists, groupId, changeOperationIsValid, requestExists, eStatus, eGroupExists);
    }

    //GC.AMR.4
    @Test
    public void alterMembershipRequestGroupDoesNotExist() throws Exception
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        long groupId = 1l;
        String uri = String.format("/groups/%d/requests/%d", groupId, TEST_REQUEST_ID);
        boolean groupExists = false;
        boolean requesterIsAuthenticated = true;
        boolean requesterIsAuthorized = true;
        boolean changeOperationIsValid = true;
        boolean requestExists = true;
        int eStatus = 404;
        boolean eGroupExists = false;
        alterMembershipRequestBase(uri, requesterIsAuthenticated, requesterIsAuthorized, groupExists, groupId, changeOperationIsValid, requestExists, eStatus, eGroupExists);
    }

    //GC.AMR.5
    @Test
    public void alterMembershipRequestGroupIdIsNull() throws Exception
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        long groupId = 1l;
        String uri = String.format("/groups/null/requests/%d", TEST_REQUEST_ID);
        boolean groupExists = true;
        boolean requesterIsAuthenticated = true;
        boolean requesterIsAuthorized = true;
        boolean changeOperationIsValid = true;
        boolean requestExists = true;
        int eStatus = 400;
        boolean eGroupExists = false;
        alterMembershipRequestBase(uri, requesterIsAuthenticated, requesterIsAuthorized, groupExists, groupId, changeOperationIsValid, requestExists, eStatus, eGroupExists);
    }

    //GC.AMR.6
    @Test
    public void alterMembershipRequestRequesterNotAuthorized() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/requests/%d", groupId, TEST_REQUEST_ID);
        boolean groupExists = true;
        boolean requesterIsAuthenticated = true;
        boolean requesterIsAuthorized = false;
        boolean changeOperationIsValid = true;
        boolean requestExists = true;
        int eStatus = 403;
        boolean eGroupExists = false;
        alterMembershipRequestBase(uri, requesterIsAuthenticated, requesterIsAuthorized, groupExists, groupId, changeOperationIsValid, requestExists, eStatus, eGroupExists);
    }

    //GC.AMR.7
    @Test
    public void alterMembershipRequestRequesterNotAuthenticated() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/requests/%d", groupId, TEST_REQUEST_ID);
        boolean groupExists = true;
        boolean requesterIsAuthenticated = false;
        boolean requesterIsAuthorized = true;
        boolean changeOperationIsValid = true;
        boolean requestExists = true;
        int eStatus = 401;
        boolean eGroupExists = false;
        alterMembershipRequestBase(uri, requesterIsAuthenticated, requesterIsAuthorized, groupExists, groupId, changeOperationIsValid, requestExists, eStatus, eGroupExists);
    }
}
