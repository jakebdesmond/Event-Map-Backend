package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.embedded.GroupUserKey;
import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.util.FrontendUrlMapper;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;

public class GroupServiceTestChangeMembership extends GroupServiceTestBase
{
    private void changeMembershipBase(GroupService.ChangeMembershipLevelOperations changeOperation, Group.PrivacyPolicies groupPrivacy, boolean userCanJoin, boolean userCanLeave, boolean eUserBelongs)
    {
        Group eGroup = new Group();
        eGroup.setMembers(new ArrayList<>());
        eGroup.setId(0l);
        eGroup.setPrivacyPolicy(groupPrivacy);
        User user = new User();
        user.setUsername("testUser123");
        user.setId(0l);
        if(!userCanLeave)
        {
            eGroup.setOwner(user);
            eGroup.addMember(new GroupUser(new GroupUserKey(eGroup, user), GroupUser.MembershipLevels.MEMBER));
        }
        else
        {
            eGroup.setOwner(new User(UserGenerator.generateUserDto()));
        }
        if(!userCanJoin)
        {
            eGroup.addMember(new GroupUser(new GroupUserKey(eGroup, user), GroupUser.MembershipLevels.MEMBER));
        }
        Group group = groupService.changeMembership(changeOperation, eGroup, user);
        assertEquals(eUserBelongs ? 1 : 0, group.getMembers().size());
        if(changeOperation == GroupService.ChangeMembershipLevelOperations.JOIN && group.getPrivacyPolicy() == Group.PrivacyPolicies.PRIVATE)
        {
            verify(groupJoinRequestRepository).save(any(GroupJoinRequest.class));
            verify(notificationService).createNotification(NotificationTextBuilder.userRequestToJoinGroupText(user, group), group.getOwner(),
                    FrontendUrlMapper.groupJoinRequestUrl(group), Notification.NotificationTypes.GROUP_JOIN_REQUEST, group.getId());
        }
        else if(changeOperation == GroupService.ChangeMembershipLevelOperations.JOIN && group.getPrivacyPolicy() == Group.PrivacyPolicies.PUBLIC && userCanJoin)
        {
            verify(notificationService).createNotification(NotificationTextBuilder.userHasJoinedGroupText(group), user,
                    FrontendUrlMapper.groupMembersUrl(group), Notification.NotificationTypes.SELF_GROUP_JOIN, group.getId());
            verify(notificationService).createNotification(NotificationTextBuilder.userHasJoinedGroupText(user, group), group.getOwner(),
                    FrontendUrlMapper.groupMembersUrl(group), Notification.NotificationTypes.GROUP_JOIN, group.getId());
        }
    }

    //GS.CM.1
    @Test
    public void changeMembership()
    {
        GroupService.ChangeMembershipLevelOperations changeOperation = GroupService.ChangeMembershipLevelOperations.JOIN;
        Group.PrivacyPolicies groupPrivacy = Group.PrivacyPolicies.PUBLIC;
        boolean userCanJoin = true;
        boolean userCanLeave = true;
        boolean eUserBelongs = true;
        changeMembershipBase(changeOperation, groupPrivacy, userCanJoin, userCanLeave, eUserBelongs);
    }

    //GS.CM.2
    @Test
    public void changeMembershipUserCannotJoin()
    {
        GroupService.ChangeMembershipLevelOperations changeOperation = GroupService.ChangeMembershipLevelOperations.JOIN;
        Group.PrivacyPolicies groupPrivacy = Group.PrivacyPolicies.PUBLIC;
        boolean userCanJoin = false;
        boolean userCanLeave = true;
        boolean eUserBelongs = true;
        changeMembershipBase(changeOperation, groupPrivacy, userCanJoin, userCanLeave, eUserBelongs);
    }

    //GS.CM.3
    @Test
    public void changeMembershipGroupIsPrivate()
    {
        GroupService.ChangeMembershipLevelOperations changeOperation = GroupService.ChangeMembershipLevelOperations.JOIN;
        Group.PrivacyPolicies groupPrivacy = Group.PrivacyPolicies.PRIVATE;
        boolean userCanJoin = true;
        boolean userCanLeave = true;
        boolean eUserBelongs = false;
        changeMembershipBase(changeOperation, groupPrivacy, userCanJoin, userCanLeave, eUserBelongs);
    }

    //GS.CM.4
    @Test
    public void changeMembershipLeave()
    {
        GroupService.ChangeMembershipLevelOperations changeOperation = GroupService.ChangeMembershipLevelOperations.LEAVE;
        Group.PrivacyPolicies groupPrivacy = Group.PrivacyPolicies.PUBLIC;
        boolean userCanJoin = true;
        boolean userCanLeave = true;
        boolean eUserBelongs = false;
        changeMembershipBase(changeOperation, groupPrivacy, userCanJoin, userCanLeave, eUserBelongs);
    }

    //GS.CM.5
    @Test
    public void changeMembershipLeaveCannotLeave()
    {
        GroupService.ChangeMembershipLevelOperations changeOperation = GroupService.ChangeMembershipLevelOperations.LEAVE;
        Group.PrivacyPolicies groupPrivacy = Group.PrivacyPolicies.PUBLIC;
        boolean userCanJoin = true;
        boolean userCanLeave = false;
        boolean eUserBelongs = true;
        changeMembershipBase(changeOperation, groupPrivacy, userCanJoin, userCanLeave, eUserBelongs);
    }
}
