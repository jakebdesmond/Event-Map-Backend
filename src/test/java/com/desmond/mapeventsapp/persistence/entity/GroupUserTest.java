package com.desmond.mapeventsapp.persistence.entity;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class GroupUserTest
{
    private void toUserListBase(int groupUserCount)
    {
        List<GroupUser> groupUserList = new ArrayList<>();
        List<User> eUserList = new ArrayList<>();
        for(long i = 0; i < groupUserCount; i++)
        {
            User user = Mockito.mock(User.class);
            Mockito.when(user.getId()).thenReturn(i);
            eUserList.add(user);
            Group group = Mockito.mock(Group.class);
            Mockito.when(group.getId()).thenReturn(i);
            GroupUser groupUser = new GroupUser(group, user, GroupUser.MembershipLevels.MEMBER);
            groupUserList.add(groupUser);
        }
        Iterable<User> aUserList = GroupUser.toUserList(groupUserList);
        assertEquals(eUserList, aUserList);
    }

    //GU.TUL.1
    @Test
    public void toUserList()
    {
        int groupUserCount = 0;
        toUserListBase(groupUserCount);
    }

    //GU.TUL.2
    @Test
    public void toUserListCountIs1()
    {
        int groupUserCount = 1;
        toUserListBase(groupUserCount);
    }

    //GU.TUL.3
    @Test
    public void toUserListCountIs2()
    {
        int groupUserCount = 2;
        toUserListBase(groupUserCount);
    }

    private void toGroupListBase(int groupUserCount)
    {
        List<GroupUser> groupUserList = new ArrayList<>();
        List<Group> eGroupList = new ArrayList<>();
        for(long i = 0; i < groupUserCount; i++)
        {
            User user = Mockito.mock(User.class);
            Mockito.when(user.getId()).thenReturn(i);
            Group group = Mockito.mock(Group.class);
            Mockito.when(group.getId()).thenReturn(i);
            eGroupList.add(group);
            GroupUser groupUser = new GroupUser(group, user, GroupUser.MembershipLevels.MEMBER);
            groupUserList.add(groupUser);
        }
        Iterable<Group> aGroupList = GroupUser.toGroupList(groupUserList);
        assertEquals(eGroupList, aGroupList);
    }

    //GU.TGL.1
    @Test
    public void toGroupList()
    {
        int groupUserCount = 0;
        toGroupListBase(groupUserCount);
    }

    //GU.TGL.2
    @Test
    public void toGroupListCountIs1()
    {
        int groupUserCount = 1;
        toGroupListBase(groupUserCount);
    }

    //GU.TGL.3
    @Test
    public void toGroupListCountIs2()
    {
        int groupUserCount = 2;
        toGroupListBase(groupUserCount);
    }
}
