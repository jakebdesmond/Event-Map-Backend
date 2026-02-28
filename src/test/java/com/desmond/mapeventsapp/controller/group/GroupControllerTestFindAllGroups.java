package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.ResultMatcher;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestFindAllGroups extends GroupControllerTestBase
{
    private static long TEST_USER_ID = 3l;

    private void findAllGroupsBase(int groupCount, int eStatus, ResultMatcher groupListMatcher) throws Exception
    {
        Iterable<Group> groups = GroupGenerator.randomGroupList(groupCount);
        Mockito.when(groupService.allGroups()).thenReturn(groups);
        List<GroupResource> groupResourceList = new ArrayList<>();
        for(Group group : groups)
        {
            groupResourceList.add(GroupResource.createGroupResourceUnsecured(group, null));
        }
        Mockito.when(groupService.createGroupResourcesWithAcl(any(), any())).thenReturn(groupResourceList);
        mockMvc.perform(get("/groups"))
                .andExpect(status().is(eStatus))
                .andExpect(groupListMatcher);
    }

    private ResultMatcher groupListDoesNotExistMatcher()
    {
        return jsonPath("$._embedded.groupResourceList").doesNotExist();
    }

    private ResultMatcher groupListHasSizeMatcher(int size)
    {
        return jsonPath("$._embedded.groupResourceList", hasSize(size));
    }

    //GC.FAG.1
    @Test
    public void findAllGroups() throws Exception
    {
        int groupCount = 0;
        int eStatus = 200;
        ResultMatcher groupListMatcher = groupListDoesNotExistMatcher();
        findAllGroupsBase(groupCount, eStatus, groupListMatcher);
    }

    //GC.FAG.2
    @Test
    public void findAllGroupsOneGroup() throws Exception
    {
        int groupCount = 1;
        int eStatus = 200;
        ResultMatcher groupListMatcher = groupListHasSizeMatcher(groupCount);
        findAllGroupsBase(groupCount, eStatus, groupListMatcher);
    }
}
