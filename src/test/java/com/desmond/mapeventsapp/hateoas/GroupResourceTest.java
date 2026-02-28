package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupUser;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.entity.embedded.GroupUserKey;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.hateoas.Link;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class GroupResourceTest
{
    //GR.CC.1
    @Test
    public void commonConstruct()
    {
        long groupId = 6l;
        List<GroupUser> memberListM = Mockito.mock(List.class);
        Group groupM = Mockito.mock(Group.class);
        Mockito.when(memberListM.size()).thenReturn(1);
        Mockito.when(groupM.getId()).thenReturn(groupId);
        Mockito.when(groupM.getMembers()).thenReturn(memberListM);
        GroupResource groupResource = new GroupResource();
        groupResource.commonConstruct(groupM);
        groupResource.addLinks();

        Link eLink1 = new Link(String.format("/groups/%d/owner", groupId), "owner");
        Link aLink1 = groupResource.getLink(eLink1.getRel());
        assertEquals(eLink1.getHref(), aLink1.getHref());

        Link eLink2 = new Link(String.format("/groups/%d/members", groupId), "members");
        Link aLink2 = groupResource.getLink(eLink2.getRel());
        assertEquals(eLink2.getHref(), aLink2.getHref());

        Link eLink3 = new Link(String.format("/groups/%d/open_join_requests", groupId), "open_join_requests");
        Link aLink3 = groupResource.getLink(eLink3.getRel());
        assertEquals(eLink3.getHref(), aLink3.getHref());

        Link eLink4 = new Link(String.format("/groups/%d/messageBoard", groupId), "message_board");
        Link aLink4 = groupResource.getLink(eLink4.getRel());
        assertEquals(eLink4.getHref(), aLink4.getHref());
    }

    private void calcAndSetsessionUserMembershipLevelBase(boolean userNotNull, boolean userIsMember, int memberCount, GroupUser.MembershipLevels membershipLevel, GroupUser.MembershipLevels eMembershipLevel)
    {
        User matchingUserM = Mockito.mock(User.class);
        User nonMatchingUserM = Mockito.mock(User.class);

        GroupUserKey groupUserKeyM = Mockito.mock(GroupUserKey.class);
        Mockito.when(groupUserKeyM.getUser()).thenReturn(userIsMember ? matchingUserM : nonMatchingUserM);

        GroupUser groupUserM = Mockito.mock(GroupUser.class);
        Mockito.when(groupUserM.getId()).thenReturn(groupUserKeyM);
        Mockito.when(groupUserM.getMembershipLevel()).thenReturn(membershipLevel);

        List<GroupUser> memberList = new ArrayList<>();
        if(memberCount == 1)
        {
            memberList.add(groupUserM);
        }
        Group groupM = Mockito.mock(Group.class);
        Mockito.when(groupM.getMembers()).thenReturn(memberList);

        GroupResource groupResource = new GroupResource();
        groupResource.setGroup(groupM);
        User sessionUserM = userNotNull ? matchingUserM : null;
        groupResource.calcAndSetsessionUserMembershipLevel(sessionUserM);
        assertEquals(eMembershipLevel, groupResource.getSessionUserMembershipLevel());
    }

    //GR.CASRUP.1
    @Test
    public void calcAndSetsessionUserMembershipLevel()
    {
        boolean sessionUserNotNull = true;
        boolean sessionUserIsMember = true;
        int memberCount = 1;
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.MEMBER;
        GroupUser.MembershipLevels eMembershipLevel = GroupUser.MembershipLevels.MEMBER;
        calcAndSetsessionUserMembershipLevelBase(sessionUserNotNull, sessionUserIsMember, memberCount, membershipLevel, eMembershipLevel);
    }

    //GR.CASRUP.2
    @Test
    public void calcAndSetsessionUserMembershipLevelMemberCountIs0()
    {
        boolean sessionUserNotNull = true;
        boolean sessionUserIsMember = false;
        int memberCount = 0;
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.MEMBER;
        GroupUser.MembershipLevels eMembershipLevel = GroupUser.MembershipLevels.NONE;
        calcAndSetsessionUserMembershipLevelBase(sessionUserNotNull, sessionUserIsMember, memberCount, membershipLevel, eMembershipLevel);
    }

    //GR.CASRUP.3
    @Test
    public void calcAndSetsessionUserMembershipLevelSessionUserIsNotMember()
    {
        boolean sessionUserNotNull = true;
        boolean sessionUserIsMember = false;
        int memberCount = 1;
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.MEMBER;
        GroupUser.MembershipLevels eMembershipLevel = GroupUser.MembershipLevels.NONE;
        calcAndSetsessionUserMembershipLevelBase(sessionUserNotNull, sessionUserIsMember, memberCount, membershipLevel, eMembershipLevel);
    }

    //GR.CASRUP.4
    @Test
    public void calcAndSetsessionUserMembershipLevelSessionUserIsNull()
    {
        boolean sessionUserNotNull = false;
        boolean sessionUserIsMember = false;
        int memberCount = 1;
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.MEMBER;
        GroupUser.MembershipLevels eMembershipLevel = GroupUser.MembershipLevels.NONE;
        calcAndSetsessionUserMembershipLevelBase(sessionUserNotNull, sessionUserIsMember, memberCount, membershipLevel, eMembershipLevel);
    }
}
