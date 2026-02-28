package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.persistence.entity.embedded.GroupUserKey;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;

public class GroupTest
{
    private void equalsHashCodeBase(boolean classIsSame, boolean idIsSame, boolean groupNameIsSame, boolean eResult)
    {
        Group group = Group.builder().groupName("testGroup123").build();
        group.setId(6l);
        Object group2 = classIsSame ?  Group.builder().groupName(groupNameIsSame ? group.getGroupName() : "notsame1").build() : new Event();
        if(group2 instanceof Group)
        {
            ((Group)group2).setId(idIsSame ? group.getId() : group.getId() + 1);
        }
        boolean aResult = group.equals(group2) && group.hashCode() == group2.hashCode();
        assertEquals(eResult, aResult);
    }

    //G.EHC.1
    @Test
    public void equalsHashCode()
    {
        boolean classIsSame = true;
        boolean idIsSame = true;
        boolean groupNameIsSame = true;
        boolean eResult = true;
        equalsHashCodeBase(classIsSame, idIsSame, groupNameIsSame, eResult);
    }

    //G.EHC.2
    @Test
    public void equalsHashCodeGroupNameIsNotSame()
    {
        boolean classIsSame = true;
        boolean idIsSame = true;
        boolean groupNameIsSame = false;
        boolean eResult = false;
        equalsHashCodeBase(classIsSame, idIsSame, groupNameIsSame, eResult);
    }

    //G.EHC.3
    @Test
    public void equalsHashCodeIdIsNotSame()
    {
        boolean classIsSame = true;
        boolean idIsSame = false;
        boolean groupNameIsSame = true;
        boolean eResult = false;
        equalsHashCodeBase(classIsSame, idIsSame, groupNameIsSame, eResult);
    }

    //G.EHC.4
    @Test
    public void equalsHashCodeClassIsNotSame()
    {
        boolean classIsSame = false;
        boolean idIsSame = false;
        boolean groupNameIsSame = false;
        boolean eResult = false;
        equalsHashCodeBase(classIsSame, idIsSame, groupNameIsSame, eResult);
    }

    private void userCanApproveMembershipRequestsBase(boolean userIsOwner, boolean userNotNull, boolean eHasAuth)
    {
        User user1 = new User();
        user1.setUsername("user1");
        User user2 = new User();
        user2.setUsername("user2");
        Group group = new Group();
        group.setOwner(userIsOwner ? user1 : user2);
        boolean hasAuth = group.userCanApproveMembershipRequests(userNotNull ? user1 : null);
        assertEquals(eHasAuth, hasAuth);
    }

    //GS.UCA.1
    @Test
    public void userCanApproveMembershipRequests()
    {
        boolean userIsOwner = true;
        boolean userNotNull = true;
        boolean eHasAuth = true;
        userCanApproveMembershipRequestsBase(userIsOwner, userNotNull, eHasAuth);
    }

    //GS.UCA.2
    @Test
    public void userCanApproveMembershipRequestsUserIsNull()
    {
        boolean userIsOwner = false;
        boolean userNotNull = false;
        boolean eHasAuth = false;
        userCanApproveMembershipRequestsBase(userIsOwner, userNotNull, eHasAuth);
    }

    //GS.UCA.3
    @Test
    public void userCanApproveMembershipRequestsUserIsNotOwner()
    {
        boolean userIsOwner = false;
        boolean userNotNull = true;
        boolean eHasAuth = false;
        userCanApproveMembershipRequestsBase(userIsOwner, userNotNull, eHasAuth);
    }

    private void userCanJoinGroupBase(boolean userIsMember, boolean userNotNull, boolean eHasAuth)
    {
        User user = new User();
        user.setUsername("user");
        Group group = new Group();
        group.setMembers(new ArrayList<>());
        if(userIsMember)
        {
            group.addMember(new GroupUser(new GroupUserKey(group, user), GroupUser.MembershipLevels.MEMBER));
        }
        boolean hasAuth = group.userCanJoin(userNotNull ? user : null);
        assertEquals(eHasAuth, hasAuth);
    }

    //GS.UCJ.1
    @Test
    public void userCanJoinGroup()
    {
        boolean userIsMember = true;
        boolean userNotNull = true;
        boolean eHasAuth = false;
        userCanJoinGroupBase(userIsMember, userNotNull, eHasAuth);
    }

    //GS.UCJ.2
    @Test
    public void userCanJoinGroupUserIsNull()
    {
        boolean userIsMember = false;
        boolean userNotNull = false;
        boolean eHasAuth = false;
        userCanJoinGroupBase(userIsMember, userNotNull, eHasAuth);
    }

    //GS.UCJ.3
    @Test
    public void userCanJoinGroupUserIsNotMember()
    {
        boolean userIsMember = false;
        boolean userNotNull = true;
        boolean eHasAuth = true;
        userCanJoinGroupBase(userIsMember, userNotNull, eHasAuth);
    }

    private void userCanLeaveGroupBase(boolean userIsOwner, boolean userNotNull, boolean eHasAuth)
    {
        User user1 = new User();
        user1.setUsername("user1");
        User user2 = new User();
        user2.setUsername("user2");
        Group group = new Group();
        group.setOwner(userIsOwner ? user1 : user2);
        boolean hasAuth = group.userCanLeave(userNotNull ? user1 : null);
        assertEquals(eHasAuth, hasAuth);
    }

    @Test
    //GS.UCL.1
    public void userCanLeaveGroup()
    {
        boolean userIsOwner = true;
        boolean userNotNull = true;
        boolean eHasAuth = false;
        userCanLeaveGroupBase(userIsOwner, userNotNull, eHasAuth);
    }

    @Test
    //GS.UCL.2
    public void userCanLeaveGroupUserIsNull()
    {
        boolean userIsOwner = true;
        boolean userNotNull = false;
        boolean eHasAuth = false;
        userCanLeaveGroupBase(userIsOwner, userNotNull, eHasAuth);
    }

    @Test
    //GS.UCL.3
    public void userCanLeaveGroupUserIsNotOwner()
    {
        boolean userIsOwner = false;
        boolean userNotNull = true;
        boolean eHasAuth = true;
        userCanLeaveGroupBase(userIsOwner, userNotNull, eHasAuth);
    }

    private void userCanCreateEventForGroupBase(boolean userIsMember, boolean userNotNull, boolean eHasAuth)
    {
        User user = new User();
        user.setUsername("user");
        Group group = new Group();
        group.setMembers(new ArrayList<>());
        if(userIsMember)
        {
            group.addMember(new GroupUser(new GroupUserKey(group, user), GroupUser.MembershipLevels.MEMBER));
        }
        boolean hasAuth = group.userCanCreateEventForGroup(userNotNull ? user : null);
        assertEquals(eHasAuth, hasAuth);
    }

    @Test
    //GS.UCC.1
    public void userCanCreateEventForGroup()
    {
        boolean userIsMember = true;
        boolean userNotNull = true;
        boolean eHasAuth = true;
        userCanCreateEventForGroupBase(userIsMember, userNotNull, eHasAuth);
    }

    @Test
    //GS.UCC.2
    public void userCanCreateEventForGroupUserIsNull()
    {
        boolean userIsMember = true;
        boolean userNotNull = false;
        boolean eHasAuth = false;
        userCanCreateEventForGroupBase(userIsMember, userNotNull, eHasAuth);
    }

    @Test
    //GS.UCC.3
    public void userCanCreateEventForGroupUserNotMember()
    {
        boolean userIsMember = false;
        boolean userNotNull = true;
        boolean eHasAuth = false;
        userCanCreateEventForGroupBase(userIsMember, userNotNull, eHasAuth);
    }

    private void userCanUpdateProfilePictureBase(boolean userIsMember, boolean userNotNull, boolean eHasAuth)
    {
        User user = new User();
        user.setUsername("user");
        Group group = new Group();
        group.setMembers(new ArrayList<>());
        if(userIsMember)
        {
            group.addMember(new GroupUser(new GroupUserKey(group, user), GroupUser.MembershipLevels.MEMBER));
        }
        boolean hasAuth = group.userCanCreateEventForGroup(userNotNull ? user : null);
        assertEquals(eHasAuth, hasAuth);
    }

    @Test
    //G.ECUPP.1
    public void userCanUpdateProfilePicture()
    {
        boolean userIsMember = true;
        boolean userNotNull = true;
        boolean eHasAuth = true;
        userCanUpdateProfilePictureBase(userIsMember, userNotNull, eHasAuth);
    }

    @Test
    //G.ECUPP.2
    public void userCanUpdateProfilePictureUserIsNull()
    {
        boolean userIsMember = true;
        boolean userNotNull = false;
        boolean eHasAuth = false;
        userCanUpdateProfilePictureBase(userIsMember, userNotNull, eHasAuth);
    }

    @Test
    //G.ECUPP.3
    public void userCanUpdateProfilePictureUserNotMember()
    {
        boolean userIsMember = false;
        boolean userNotNull = true;
        boolean eHasAuth = false;
        userCanUpdateProfilePictureBase(userIsMember, userNotNull, eHasAuth);
    }

    private void containsMemberWithIdBase(int membersCount, boolean hasMatch, boolean eResult)
    {
        Group group = Group.builder().members(new ArrayList<>()).build();
        User matchingUser = Mockito.mock(User.class);
        long id = 5l;
        Mockito.when(matchingUser.getId()).thenReturn(id);
        User nonMatchingUser = Mockito.mock(User.class);
        Mockito.when(nonMatchingUser.getId()).thenReturn(id + 1);
        GroupUser groupUser = Mockito.mock(GroupUser.class);
        GroupUserKey key = Mockito.mock(GroupUserKey.class);
        Mockito.when(key.getUser()).thenReturn(hasMatch ? matchingUser : nonMatchingUser);
        Mockito.when(groupUser.getId()).thenReturn(key);
        if(membersCount == 1)
        {
            group.getMembers().add(groupUser);
        }
        boolean aResult = group.containsMemberWithId(id) && group.containsMember(matchingUser);
        assertEquals(eResult, aResult);
    }

    //G.CMWI.1
    @Test
    public void containsMemberWithId()
    {
        int membersCount = 1;
        boolean hasMatch = true;
        boolean eResult = true;
        containsMemberWithIdBase(membersCount, hasMatch, eResult);
    }

    //G.CMWI.2
    @Test
    public void containsMemberWithIdNoMatch()
    {
        int membersCount = 1;
        boolean hasMatch = false;
        boolean eResult = false;
        containsMemberWithIdBase(membersCount, hasMatch, eResult);
    }

    //G.CMWI.3
    @Test
    public void containsMemberWithIdNoMembers()
    {
        int membersCount = 0;
        boolean hasMatch = false;
        boolean eResult = false;
        containsMemberWithIdBase(membersCount, hasMatch, eResult);
    }

    private void removeMemberBase(int membersCount, boolean hasMatch, boolean eResult)
    {
        Group group = Group.builder().members(new ArrayList<>()).build();
        User user = Mockito.mock(User.class);
        GroupUser groupUser = Mockito.mock(GroupUser.class);
        GroupUserKey key = Mockito.mock(GroupUserKey.class);
        Mockito.when(key.getUser()).thenReturn(user);
        Mockito.when(groupUser.getId()).thenReturn(key);
        if(membersCount == 1)
        {
            group.getMembers().add(groupUser);
        }
        boolean aResult = group.removeMember(hasMatch ? groupUser : Mockito.mock(GroupUser.class));
        assertEquals(eResult, aResult);
    }

    //G.RGU.1
    @Test
    public void removeMember()
    {
        int membersCount = 1;
        boolean hasMatch = true;
        boolean eResult = true;
        removeMemberBase(membersCount, hasMatch, eResult);
    }

    //G.RGU.2
    @Test
    public void removeMemberNoMatch()
    {
        int membersCount = 1;
        boolean hasMatch = false;
        boolean eResult = false;
        removeMemberBase(membersCount, hasMatch, eResult);
    }

    //G.CMWI.3
    @Test
    public void removeMemberNoMembers()
    {
        int membersCount = 0;
        boolean hasMatch = false;
        boolean eResult = false;
        removeMemberBase(membersCount, hasMatch, eResult);
    }
}
