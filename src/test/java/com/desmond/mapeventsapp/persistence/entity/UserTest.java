package com.desmond.mapeventsapp.persistence.entity;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static org.junit.Assert.assertEquals;

public class UserTest
{
    private void groupsBelongingToBase(User user, boolean userAlreadyBelongs, boolean eResult, Function<GroupUser, Boolean> function)
    {
        Group group = Group.builder().groupName("testGroup123").build();
        GroupUser groupUser = new GroupUser(group, user, GroupUser.MembershipLevels.MEMBER);
        if(userAlreadyBelongs)
        {
            user.getGroupsBelongingTo().add(groupUser);
        }
        boolean aResult = function.apply(groupUser);
        assertEquals(eResult, aResult);
    }

    private void addGroupsBelongingToBase(boolean userAlreadyBelongs, boolean eUserWasAdded)
    {
        User user = User.builder().username("testUser123").groupsBelongingTo(new ArrayList<>()).build();
        groupsBelongingToBase(user, userAlreadyBelongs, eUserWasAdded, (GroupUser groupUser) -> user.addGroupsBelongingTo(groupUser));
    }

    //UE.AGBT.1
    @Test
    public void addGroupsBelongingTo()
    {
        boolean userAlreadyBelongs = false;
        boolean eUserWasAdded = true;
        addGroupsBelongingToBase(userAlreadyBelongs, eUserWasAdded);
    }

    //UE.AGBT.2
    @Test
    public void addGroupsBelongingToUserAlreadyBelongs()
    {
        boolean userAlreadyBelongs = true;
        boolean eUserWasAdded = false;
        addGroupsBelongingToBase(userAlreadyBelongs, eUserWasAdded);
    }

    private void removeGroupsBelongingToBase(boolean userAlreadyBelongs, boolean eUserWasRemoved)
    {
        User user = User.builder().username("testUser123").groupsBelongingTo(new ArrayList<>()).build();

        groupsBelongingToBase(user, userAlreadyBelongs, eUserWasRemoved, (GroupUser groupUser) -> user.removeGroupsBelongingTo(groupUser));
    }

    //UE.RGBT.1
    @Test
    public void removeGroupsBelongingTo()
    {
        boolean userAlreadyBelongs = false;
        boolean eUserWasRemoved = false;
        removeGroupsBelongingToBase(userAlreadyBelongs, eUserWasRemoved);
    }

    //UE.RGBT.2
    @Test
    public void removeGroupsBelongingToUserAlreadyBelongs()
    {
        boolean userAlreadyBelongs = true;
        boolean eUserWasRemoved = true;
        removeGroupsBelongingToBase(userAlreadyBelongs, eUserWasRemoved);
    }

    private void equalsHashCodeBase(boolean isSameClass, boolean isSameId, boolean isSameUsername, boolean isSameEmail, boolean eResult)
    {
        User user = User.builder().username("testUsername").email("testEmail").build();
        user.setId(4l);
        Object user2 = isSameClass ? User.builder().username(isSameUsername ? user.getUsername() : "notsame1").email(isSameEmail ? user.getEmail() : "notsame2").build() : new Group();
        if(user2 instanceof User)
        {
            ((User)user2).setId(isSameId ? user.getId() : user.getId()+1);
        }
        assertEquals(eResult, user.equals(user2));
        assertEquals(eResult, user.hashCode() == user2.hashCode());
    }

    //U.E.1
    @Test
    public void equalsHashCodeTest()
    {
        boolean isSameClass = true;
        boolean isSameId = true;
        boolean isSameUsername = true;
        boolean isSameEmail = true;
        boolean eResult = true;
        equalsHashCodeBase(isSameClass, isSameId, isSameUsername, isSameEmail, eResult);
    }

    //U.E.2
    @Test
    public void equalsHashCodeEmailIsNotSame()
    {
        boolean isSameClass = true;
        boolean isSameId = true;
        boolean isSameUsername = true;
        boolean isSameEmail = false;
        boolean eResult = false;
        equalsHashCodeBase(isSameClass, isSameId, isSameUsername, isSameEmail, eResult);
    }

    //U.E.3
    @Test
    public void equalsHashCodeUsernameIsNotSame()
    {
        boolean isSameClass = true;
        boolean isSameId = true;
        boolean isSameUsername = false;
        boolean isSameEmail = true;
        boolean eResult = false;
        equalsHashCodeBase(isSameClass, isSameId, isSameUsername, isSameEmail, eResult);
    }

    //U.E.4
    @Test
    public void equalsHashCodeIdIsNotSame()
    {
        boolean isSameClass = true;
        boolean isSameId = false;
        boolean isSameUsername = true;
        boolean isSameEmail = true;
        boolean eResult = false;
        equalsHashCodeBase(isSameClass, isSameId, isSameUsername, isSameEmail, eResult);
    }

    //U.E.5
    @Test
    public void equalsHashCodeClassIsNotSame()
    {
        boolean isSameClass = false;
        boolean isSameId = false;
        boolean isSameUsername = false;
        boolean isSameEmail = false;
        boolean eResult = false;
        equalsHashCodeBase(isSameClass, isSameId, isSameUsername, isSameEmail, eResult);
    }

    private void eventsAttendingBase(User user, boolean alreadyAttending, boolean eResult, Function<Event, Boolean> function)
    {
        Event event = Event.builder().eventName("testEvent123").build();
        if(alreadyAttending)
        {
            user.getEventsAttending().add(event);
        }
        assertEquals(eResult, function.apply(event));
    }

    private void attendEventBase(boolean alreadyAttending, boolean eResult)
    {
        User user = User.builder().username("testUser123").eventsAttending(new ArrayList<>()).build();
        eventsAttendingBase(user, alreadyAttending, eResult, (Event event) -> user.attendEvent(event));
    }

    //U.AE.1
    @Test
    public void attendEvent()
    {
        boolean alreadyAttending = false;
        boolean eResult = true;
        attendEventBase(alreadyAttending, eResult);
    }

    //U.AE.2
    @Test
    public void attendEventAlreadyAttending()
    {
        boolean alreadyAttending = true;
        boolean eResult = false;
        attendEventBase(alreadyAttending, eResult);
    }

    private void unattendEventBase(boolean alreadyAttending, boolean eResult)
    {
        User user = User.builder().username("testUser123").eventsAttending(new ArrayList<>()).build();
        eventsAttendingBase(user, alreadyAttending, eResult, (Event event) -> user.unattendEvent(event));
    }

    //U.UE.1
    @Test
    public void unattendEvent()
    {
        boolean alreadyAttending = false;
        boolean eResult = false;
        unattendEventBase(alreadyAttending, eResult);
    }

    //U.UE.2
    @Test
    public void unattendEventAlreadyAttending()
    {
        boolean alreadyAttending = true;
        boolean eResult = true;
        unattendEventBase(alreadyAttending, eResult);
    }

    private void findAllGroupsBase(int groupCount)
    {
        List<Group> eGroupList = new ArrayList<>();
        User user = User.builder().username("testUser123").groupsBelongingTo(new ArrayList<>()).build();
        for(long i = 0l; i < groupCount; i++)
        {
            Group group = Group.builder().groupName("groupname" + i).build();
            group.setId(i);
            eGroupList.add(group);
            GroupUser groupUser = new GroupUser(group, user, GroupUser.MembershipLevels.MEMBER);
            user.getGroupsBelongingTo().add(groupUser);
        }
        List<Group> aGroupList = (List<Group>)user.findAllGroups();
        assertEquals(eGroupList, aGroupList);
    }

    //U.FAG.1
    @Test
    public void findAllGroups()
    {
        int groupCount = 0;
        findAllGroupsBase(groupCount);
    }

    //U.FAG.2
    @Test
    public void findAllGroupsGroupCount1()
    {
        int groupCount = 1;
        findAllGroupsBase(groupCount);
    }

    //U.FAG.3
    @Test
    public void findAllGroupsGroupCount2()
    {
        int groupCount = 2;
        findAllGroupsBase(groupCount);
    }

    private void findGroupUserForGroupBase(boolean groupExists, int groupListLength)
    {
        User user = User.builder().username("testUser123").groupsBelongingTo(new ArrayList<>()).build();
        Group group1 = Group.builder().groupName("testGroup1").build();
        GroupUser groupUser = new GroupUser(group1, user, GroupUser.MembershipLevels.MEMBER);
        if(groupListLength > 0)
        {
            user.getGroupsBelongingTo().add(groupUser);
        }
        Group group2 = groupExists ? Group.builder().groupName("testGroup1").build() : Group.builder().groupName("testGroup2").build();
        GroupUser eGroupUser = groupExists && groupListLength > 0 ? groupUser : null;
        assertEquals(eGroupUser, user.findGroupUserForGroup(group2));
    }

    //U.FGUFG.1
    @Test
    public void findGroupUserForGroup()
    {
        boolean groupExists = true;
        int groupListLength = 1;
        findGroupUserForGroupBase(groupExists, groupListLength);
    }

    //U.FGUFG.2
    @Test
    public void findGroupUserForGroupGroupDoesNotExist()
    {
        boolean groupExists = false;
        int groupListLength = 1;
        findGroupUserForGroupBase(groupExists, groupListLength);
    }

    //U.FGUFG.3
    @Test
    public void findGroupUserForGroupGroupListLengthIs0()
    {
        boolean groupExists = false;
        int groupListLength = 0;
        findGroupUserForGroupBase(groupExists, groupListLength);
    }
}
