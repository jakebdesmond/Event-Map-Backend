package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.persistence.entity.Group;
import org.junit.Test;
import org.mockito.Mockito;

import javax.persistence.EntityNotFoundException;
import java.util.Optional;

import static org.junit.Assert.assertEquals;

public class GroupServiceTestFindById extends GroupServiceTestBase
{
    private void findByIdBase(boolean groupExists)
    {
        long id = 0;
        Group eGroup = new Group();
        eGroup.setId(id);
        Mockito.when(groupRepository.findById(id)).thenReturn(groupExists ? Optional.of(eGroup) : Optional.empty());
        Group group = groupService.findById(id);
        if(groupExists)
        {
            assertEquals(eGroup.getId(), group.getId());
        }
    }

    @Test
    public void findById()
    {
        boolean groupExists = true;
        findByIdBase(groupExists);
    }

    @Test(expected = EntityNotFoundException.class)
    public void findByIdGroupDoesNotExist()
    {
        boolean groupExists = false;
        findByIdBase(groupExists);
    }
}
