package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;

public class GroupServiceTestCreateGroup extends GroupServiceTestBase
{
    @Test
    public void createGroup()
    {
        GroupDto dto = GroupGenerator.createGroupDto();
        MessageBoard mb = new MessageBoard();
        mb.setId(0l);
        User owner = new User(UserGenerator.generateUserDto());
        Group eGroup = new Group(dto, owner);
        eGroup.setId(0l);
        Mockito.when(groupRepository.save(any(Group.class))).thenReturn(eGroup);
        Group group = groupService.createGroupWithAuthentication(dto, owner);
        assertEquals(eGroup, group);
    }
}
