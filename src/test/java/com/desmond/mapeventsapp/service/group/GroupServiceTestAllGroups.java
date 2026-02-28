package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.persistence.entity.Group;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class GroupServiceTestAllGroups extends GroupServiceTestBase
{
    private void testAllGroupsBase(int groupCount)
    {
        List<Group> eGroupList = GroupGenerator.randomGroupList(groupCount);
        for(Group group : eGroupList)
        {
            group.setPrivacyPolicy(Group.PrivacyPolicies.PUBLIC);
        }
        Mockito.when(groupRepository.findAll()).thenReturn(eGroupList);
        List<Group> groupList = (List<Group>)groupService.allGroups();
        assertEquals(eGroupList.size(), groupList.size());
    }

    //GS.AG.1
    @Test
    public void testAllGroupsZero()
    {
        int groupCount = 0;
        testAllGroupsBase(groupCount);
    }

    //GS.AG.2
    @Test
    public void testAllGroupsOne()
    {
        int groupCount = 1;
        testAllGroupsBase(groupCount);
    }

    //GS.AG.3
    @Test
    public void testAllGroupsTwo()
    {
        int groupCount = 2;
        testAllGroupsBase(groupCount);
    }
}
