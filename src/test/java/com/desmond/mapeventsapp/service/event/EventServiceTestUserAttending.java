package com.desmond.mapeventsapp.service.event;

import com.desmond.mapeventsapp.helpers.GroupUserGenerator;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.util.FrontendUrlMapper;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.LinkedList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;

public class EventServiceTestUserAttending extends EventServiceTestBase
{
    private void addUserAttendingEventBase(boolean isAlreadyAttending, boolean ownerIsUser)
    {
        User user = Mockito.mock(User.class);
        User userOwner = Mockito.mock(User.class);
        Mockito.when(user.attendEvent(any())).thenReturn(!isAlreadyAttending);
        Mockito.when(user.getUsername()).thenReturn("testUser");

        Event event = Mockito.mock(Event.class);
        Mockito.when(event.getId()).thenReturn(93l);
        Mockito.when(event.getEventName()).thenReturn("testEvent");
        if(ownerIsUser)
        {
            Mockito.when(event.getOwner()).thenReturn(userOwner);
        }
        else
        {
            Group groupOwner = Mockito.mock(Group.class);
            List<GroupUser> groupUserList = GroupUserGenerator.generateGroupUsers(userOwner, groupOwner);
            Mockito.when(groupOwner.getMembers()).thenReturn(groupUserList);
            Mockito.when(event.getOwner()).thenReturn(groupOwner);
        }
        Mockito.when(event.addUserAttending(any())).thenReturn(!isAlreadyAttending);

        eventService.addUserAttendingEvent(user, event);
        Mockito.verify(eventRepository, Mockito.times(!isAlreadyAttending ? 1 : 0)).save(any());
        boolean shouldSendNotification = !isAlreadyAttending;
        // since notificationService is mocked, a call to notificationService.createNotificationForUsersAsync will not also call notificationService.createNotification
        Mockito.verify(notificationService, Mockito.times(shouldSendNotification && ownerIsUser ? 1 : 0)).
                createNotification(anyObject(), anyObject(), anyObject(), anyObject(), anyObject());
        if(!ownerIsUser)
        {
            Mockito.verify(notificationService, Mockito.times(shouldSendNotification ? 1 : 0)).createNotificationForUsersAsync(anyObject(), anyObject(), anyObject(), anyObject(), anyObject());
        }
    }

    // ES.AUAE.1
    @Test
    public void userNotAttendingOwnerIsUser()
    {
        boolean isAlreadyAttending = false;
        boolean ownerIsUser = true;
        addUserAttendingEventBase(isAlreadyAttending, ownerIsUser);
    }

    // ES.AUAE.2
    @Test
    public void userNotAttendingOwnerIsGroup()
    {
        boolean isAlreadyAttending = false;
        boolean ownerIsUser = false;
        addUserAttendingEventBase(isAlreadyAttending, ownerIsUser);
    }

    // ES.AUAE.3
    @Test
    public void userIsAttending()
    {
        // add tests for notification
        boolean isAlreadyAttending = true;
        boolean ownerIsUser = false;
        addUserAttendingEventBase(isAlreadyAttending, ownerIsUser);
    }
}
