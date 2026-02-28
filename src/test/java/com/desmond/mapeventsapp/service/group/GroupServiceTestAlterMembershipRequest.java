package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.embedded.GroupUserKey;
import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.util.FrontendUrlMapper;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.Assert.assertEquals;

public class GroupServiceTestAlterMembershipRequest extends GroupServiceTestBase
{
    private void alterMembershipRequestBase(GroupService.ChangeMembershipResponseOperations operation, boolean userNotNull, boolean userHasAuth, boolean requestExists, boolean eUserIsMember) throws EntityNotFoundException
    {
        User respondingUser = new User(UserGenerator.generateUserDto());
        respondingUser.setId(0l);
        User sessionUser = new User(UserGenerator.generateUserDto());
        sessionUser.setId(1l);
        Group eGroup = new Group();
        eGroup.setId(0l);
        eGroup.setMembers(new ArrayList<>());
        eGroup.setOwner(userHasAuth && userNotNull ? respondingUser : new User(UserGenerator.generateUserDto()));
        eGroup.addMember(new GroupUser(new GroupUserKey(eGroup, eGroup.getOwner()), GroupUser.MembershipLevels.ADMIN));
        GroupJoinRequest groupJoinRequest = new GroupJoinRequest(0l, sessionUser, eGroup);
        if(requestExists)
        {
            Mockito.when(groupJoinRequestRepository.findById(groupJoinRequest.getId())).thenReturn(Optional.of(groupJoinRequest));
        }
        else
        {
            Mockito.when(groupJoinRequestRepository.findById(groupJoinRequest.getId())).thenReturn(Optional.empty());
        }
        Group group = groupService.alterMembershipRequestWithAcl(eGroup, groupJoinRequest.getId(), operation);
        if(eUserIsMember)
        {
            assertEquals(2, group.getMembers().size());
        }
        if(userNotNull && userHasAuth && requestExists)
        {
            Mockito.verify(groupJoinRequestRepository).deleteById(groupJoinRequest.getId());
            if(operation == GroupService.ChangeMembershipResponseOperations.APPROVE)
            {
                Mockito.verify(notificationService).createNotification(NotificationTextBuilder.groupJoinApprovalText(group), sessionUser,
                        FrontendUrlMapper.groupMembersUrl(group), Notification.NotificationTypes.GROUP_JOIN_APPROVE, group.getId());
            }
            else if(operation == GroupService.ChangeMembershipResponseOperations.DENY)
            {
                Mockito.verify(notificationService).createNotification(NotificationTextBuilder.groupJoinDenialText(group), sessionUser,
                        FrontendUrlMapper.groupUrl(group), Notification.NotificationTypes.GROUP_JOIN_DENY, group.getId());
            }
        }
    }

    //GS.AMR.1
    @Test
    public void alterMembershipRequest() throws EntityNotFoundException
    {
        GroupService.ChangeMembershipResponseOperations operation = GroupService.ChangeMembershipResponseOperations.APPROVE;
        boolean userNotNull = true;
        boolean userHasAuth = true;
        boolean requestExists = true;
        boolean eUserIsMember = true;
        alterMembershipRequestBase(operation, userNotNull, userHasAuth, requestExists, eUserIsMember);
    }

    //GS.AMR.2
    @Test(expected = EntityNotFoundException.class)
    public void alterMembershipRequestRequestDoesNotExist() throws EntityNotFoundException
    {
        GroupService.ChangeMembershipResponseOperations operation = GroupService.ChangeMembershipResponseOperations.APPROVE;
        boolean userNotNull = true;
        boolean userHasAuth = true;
        boolean requestExists = false;
        boolean eUserIsMember = false;
        alterMembershipRequestBase(operation, userNotNull, userHasAuth, requestExists, eUserIsMember);
    }

    //GS.AMR.3
    @Test
    public void alterMembershipRequestWithDeny() throws EntityNotFoundException
    {
        GroupService.ChangeMembershipResponseOperations operation = GroupService.ChangeMembershipResponseOperations.DENY;
        boolean userNotNull = true;
        boolean userHasAuth = true;
        boolean requestExists = true;
        boolean eUserIsMember = false;
        alterMembershipRequestBase(operation, userNotNull, userHasAuth, requestExists, eUserIsMember);
    }
}
