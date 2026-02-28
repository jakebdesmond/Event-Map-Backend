package com.desmond.mapeventsapp.controller.user;

import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserControllerTestUserGroups extends UserControllerTestBase
{
    String LOGGED_IN_USER = "loggedInUser1";

    private void userGroupsBase(Consumer<ResultActions> handleMockResponse, String jwt, boolean usernameIsEmpty, boolean userExists, boolean sessionUserHasAutho, int groupCount) throws Exception
    {
        String username = usernameIsEmpty ? "" : "testUser1";
        User userM = !usernameIsEmpty ? Mockito.mock(User.class) : null;
        List<Group> groups = GroupGenerator.randomGroupList(groupCount);
        if(userM != null && userExists)
        {
            Mockito.when(userM.getUsername()).thenReturn(username);
            Mockito.when(userM.findAllGroups()).thenReturn(groups);
            //FIX THIS
            Mockito.when(userService.findUserEntity(username)).thenReturn(userM);
            //Mockito.when(groupService.allGroupsForUser(loggedInUser, user)).thenReturn(groups);
            List<GroupResource> groupResources = new ArrayList<>();
            for(Group group : groups)
            {
                GroupResource groupResource = sessionUserHasAutho ? GroupResource.createGroupResourceSecured(group, null) : GroupResource.createGroupResourceUnsecured(group, null);
                groupResources.add(groupResource);
            }
            Mockito.when(groupService.createGroupResourcesWithAcl(any(), any())).thenReturn(groupResources);
        }
        else
        {
            Mockito.when(userService.findUserEntity(username)).thenThrow(EntityNotFoundException.class);
            //Mockito.when(groupService.allGroupsForUser(loggedInUser, user)).thenReturn(new ArrayList<>());
        }
        handleMockResponse.accept(mockMvc.perform(get(String.format("/users/%s/groups", username)).headers(MockMVCHelper.buildHeaders(jwt))));
    }

    //UC.FU.1
    @Test
    public void userGroups() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(LOGGED_IN_USER);
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserHasAutho = true;
        int groupCount = 0;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk());
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }

    //UC.FU.2
    @Test
    public void userGroupsOneGroup() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(LOGGED_IN_USER);
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserHasAutho = true;
        int groupCount = 1;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.groupResourceList", hasSize(groupCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }

    //UC.FU.3
    @Test
    public void userGroupsTwoGroups() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(LOGGED_IN_USER);
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserHasAutho = true;
        int groupCount = 2;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.groupResourceList", hasSize(groupCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }

    //UC.FU.3
    @Test
    public void userGroupsTwoGroupsUserDoesNotHaveAutho() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(LOGGED_IN_USER);
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserHasAutho = false;
        int groupCount = 2;
        //make sure the groups do not have links:
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.groupResourceList", hasSize(groupCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }

    //UC.FU.5
    @Test
    public void userGroupsUserDoesNotExist() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(LOGGED_IN_USER);
        boolean usernameIsEmpty = false;
        boolean userExists = false;
        boolean sessionUserHasAutho = true;
        int groupCount = 0;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isNotFound());
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }

    //UC.FU.6
    @Test
    public void userGroupsJwtNull() throws Exception
    {
        String jwt = null;
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserHasAutho = true;
        int groupCount = 0;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk());
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }

    //UC.FU.7
    @Test
    public void userGroupsJwtNullOneGroup() throws Exception
    {
        String jwt = null;
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserHasAutho = true;
        int groupCount = 1;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.groupResourceList", hasSize(groupCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }

    //UC.FU.8
    @Test
    public void userGroupsJwtNullTwoGroups() throws Exception
    {
        String jwt = null;
        boolean usernameIsEmpty = false;
        boolean userExists = true;
        boolean sessionUserHasAutho = true;
        int groupCount = 2;
        Consumer<ResultActions> handleMockResponse = ra -> {
            try {
                ra.andExpect(status().isOk())
                        .andExpect(jsonPath("$._embedded.groupResourceList", hasSize(groupCount)));
            } catch (Exception e) {e.printStackTrace();}
        };
        userGroupsBase(handleMockResponse, jwt, usernameIsEmpty, userExists, sessionUserHasAutho, groupCount);
    }
}
