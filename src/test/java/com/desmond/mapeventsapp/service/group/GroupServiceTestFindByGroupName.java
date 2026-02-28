package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.persistence.entity.Group;
import org.junit.Test;
import org.mockito.Mockito;

import javax.persistence.EntityNotFoundException;

import static org.junit.Assert.assertEquals;

public class GroupServiceTestFindByGroupName extends GroupServiceTestBase
{
    private void findByGroupNameBase(boolean groupExists)
    {
        String groupName = "testGroup123";
        Group eGroup = new Group();
        eGroup.setGroupName(groupName);
        Mockito.when(groupRepository.findByGroupName(groupName)).thenReturn(groupExists ? eGroup : null);
        Group group = groupService.findByGroupName(groupName);
        if(groupExists)
        {
            assertEquals(eGroup.getId(), group.getId());
        }
    }

    //GS.FBGN.1
    @Test
    public void findByGroupName()
    {
        boolean groupExists = true;
        findByGroupNameBase(groupExists);
    }

    //GS.FBGN.2
    @Test(expected = EntityNotFoundException.class)
    public void findByGroupNameGroupDoesNotExist()
    {
        boolean groupExists = false;
        findByGroupNameBase(groupExists);
    }
}
