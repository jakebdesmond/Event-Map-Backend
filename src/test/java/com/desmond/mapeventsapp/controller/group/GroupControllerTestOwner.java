package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.function.Consumer;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestOwner extends GroupControllerTestBase
{
    private static String USERNAME = "testUser123";

    private void groupOwnerBase(String uri, boolean userIsAuthorized, long groupId, boolean groupIdHasMatch, boolean groupOwnerNotNull, int eStatus, boolean eOwnerNotNull) throws Exception
    {
        Group group = Mockito.mock(Group.class);
        User owner = new User(UserGenerator.generateUserDto());
        owner.setUsername(USERNAME);
        owner.setId(1l);
        mockFindById(group, groupId, groupIdHasMatch);
        if(userIsAuthorized)
        {
            if(groupOwnerNotNull)
            {
                Mockito.when(groupService.findGroupOwnerWithAcl(group)).thenReturn(owner);
            }
        }
        else
        {
            Mockito.when(groupService.findGroupOwnerWithAcl(group)).thenThrow(AccessDeniedException.class);
        }
        Consumer<ResultActions> handleMockResponse = eOwnerNotNull ? ra -> {
            try {
                ra.andExpect(jsonPath("$.user.username").value(owner.getUsername()));
            } catch (Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$.user.username").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };
        handleMockResponse.accept(mockMvc.perform(get(uri))
            .andExpect(status().is(eStatus)));
    }

    //GC.GO.1
    @Test
    @WithAnonymousUser
    public void groupOwner() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/owner", groupId);
        boolean groupIdHasMatch = true;
        boolean userIsAuthorized = true;
        boolean groupOwnerNotNull = true;
        int eStatus = 200;
        boolean eOwnerNotNull = true;
        groupOwnerBase(uri, userIsAuthorized, groupId, groupIdHasMatch, groupOwnerNotNull, eStatus, eOwnerNotNull);
    }

    //GC.GO.2
    @Test
    @WithAnonymousUser
    public void groupOwnerOwnerIsNull() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/owner", groupId);
        boolean groupIdHasMatch = true;
        boolean userIsAuthorized = true;
        boolean groupOwnerNotNull = false;
        int eStatus = 200;
        boolean eOwnerNotNull = false;
        groupOwnerBase(uri, userIsAuthorized, groupId, groupIdHasMatch, groupOwnerNotNull, eStatus, eOwnerNotNull);
    }

    //GC.GO.3
    @Test
    @WithAnonymousUser
    public void groupOwnerGroupDoesNotExist() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/owner", groupId);
        boolean groupIdHasMatch = false;
        boolean userIsAuthorized = true;
        boolean groupOwnerNotNull = true;
        int eStatus = 404;
        boolean eOwnerNotNull = false;
        groupOwnerBase(uri, userIsAuthorized, groupId, groupIdHasMatch, groupOwnerNotNull, eStatus, eOwnerNotNull);
    }

    //GC.GO.4
    @Test
    @WithAnonymousUser
    public void groupOwnerGroupIdIsNull() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/null/owner");
        boolean groupIdHasMatch = false;
        boolean userIsAuthorized = true;
        boolean groupOwnerNotNull = true;
        int eStatus = 400;
        boolean eOwnerNotNull = false;
        groupOwnerBase(uri, userIsAuthorized, groupId, groupIdHasMatch, groupOwnerNotNull, eStatus, eOwnerNotNull);
    }

    //GC.GO.5
    @Test
    @WithAnonymousUser
    public void groupOwnerUserNotAuthorized() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/owner", groupId);
        boolean groupIdHasMatch = true;
        boolean userIsAuthorized = false;
        boolean groupOwnerNotNull = true;
        int eStatus = 403;
        boolean eOwnerNotNull = false;
        groupOwnerBase(uri, userIsAuthorized, groupId, groupIdHasMatch, groupOwnerNotNull, eStatus, eOwnerNotNull);
    }
}
