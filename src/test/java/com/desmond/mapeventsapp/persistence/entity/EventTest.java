package com.desmond.mapeventsapp.persistence.entity;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;

public class EventTest
{
    private void userCanViewBase(Event.EventAuthorization eventAuthorization, boolean sessionUserNotNull, boolean sessionUserHasAuth, boolean eResult)
    {
        User owner = Mockito.mock(User.class);
        Event event = Event.builder().eventAuthorization(eventAuthorization).owner(owner).build();
        User sessionUser = sessionUserNotNull ? (sessionUserHasAuth ? owner : Mockito.mock(User.class)) : null;
        boolean aResult = event.userCanView(sessionUser);
        assertEquals(eResult, aResult);
    }

    //EE.UCV.1
    @Test
    public void userCanView()
    {
        Event.EventAuthorization eventAuthorization = Event.EventAuthorization.PRIVATE;
        boolean sessionUserNotNull = true;
        boolean sessionUserHasAuth = true;
        boolean eResult = true;
        userCanViewBase(eventAuthorization, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    //EE.UCV.2
    @Test
    public void userCanViewUserDoesNotHaveBasicAuth()
    {
        Event.EventAuthorization eventAuthorization = Event.EventAuthorization.PRIVATE;
        boolean sessionUserNotNull = true;
        boolean sessionUserHasAuth = false;
        boolean eResult = false;
        userCanViewBase(eventAuthorization, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    //EE.UCV.3
    @Test
    public void userCanViewUserIsNull()
    {
        Event.EventAuthorization eventAuthorization = Event.EventAuthorization.PRIVATE;
        boolean sessionUserNotNull = false;
        boolean sessionUserHasAuth = false;
        boolean eResult = false;
        userCanViewBase(eventAuthorization, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    //EE.UCV.4
    @Test
    public void userCanViewEventIsPublic()
    {
        Event.EventAuthorization eventAuthorization = Event.EventAuthorization.PUBLIC;
        boolean sessionUserNotNull = true;
        boolean sessionUserHasAuth = true;
        boolean eResult = true;
        userCanViewBase(eventAuthorization, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    //EE.UCV.5
    @Test
    public void userCanViewEventIsPublicAndUserIsNull()
    {
        Event.EventAuthorization eventAuthorization = Event.EventAuthorization.PUBLIC;
        boolean sessionUserNotNull = false;
        boolean sessionUserHasAuth = false;
        boolean eResult = true;
        userCanViewBase(eventAuthorization, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    private void addUserAttendingBase(boolean userIsAttending, boolean eUserAdded)
    {
        List<User> attendingUsers = new ArrayList<>();
        Event event = Event.builder().attendingUsers(attendingUsers).build();
        User user = Mockito.mock(User.class);
        if(userIsAttending)
        {
            attendingUsers.add(user);
        }
        boolean aUserAdded = event.addUserAttending(user);
        assertEquals(eUserAdded, aUserAdded);
    }

    //EE.AUA.1
    @Test
    public void addUserAttending()
    {
        boolean userIsAttending = true;
        boolean eUserAdded = false;
        addUserAttendingBase(userIsAttending, eUserAdded);
    }

    //EE.AUA.2
    @Test
    public void addUserAttendingUserIsNotAlreadyAttending()
    {
        boolean userIsAttending = false;
        boolean eUserAdded = true;
        addUserAttendingBase(userIsAttending, eUserAdded);
    }

    private void removeUserAttendingBase(boolean userIsAttending, boolean eUserWasREmoved)
    {
        List<User> attendingUsers = new ArrayList<>();
        Event event = Event.builder().attendingUsers(attendingUsers).build();
        User user = Mockito.mock(User.class);
        if(userIsAttending)
        {
            attendingUsers.add(user);
        }
        boolean aUserRemoved = event.removeUserAttending(user);
        assertEquals(eUserWasREmoved, aUserRemoved);
    }

    @Test
    //EE.RUA.1
    public void removeUserAttending()
    {
        boolean userIsAttending = false;
        boolean eUserRemoved = false;
        removeUserAttendingBase(userIsAttending, eUserRemoved);
    }

    @Test
    //EE.RUA.1
    public void removeUserAttendingUserIsAttending()
    {
        boolean userIsAttending = true;
        boolean eUserRemoved = true;
        removeUserAttendingBase(userIsAttending, eUserRemoved);
    }

    private void userHasBasicAuthBase(Class<?> ownerType, boolean sessionUserNotNull, boolean sessionUserHasAuth, boolean eResult)
    {
        Group groupOwner = Mockito.mock(Group.class);
        User userOwner = Mockito.mock(User.class);
        EventOwner owner = ownerType == User.class ? userOwner : (ownerType == Group.class ? groupOwner : null);
        Event event = Event.builder().owner(owner).build();
        User sessionUser = sessionUserNotNull ? (sessionUserHasAuth ? userOwner : Mockito.mock(User.class)) : null;
        Mockito.when(groupOwner.containsMember(any(User.class))).thenReturn(sessionUserNotNull && sessionUserHasAuth);
        boolean aResult = event.userHasBasicAuth(sessionUser);
        assertEquals(eResult, aResult);
    }

    @Test
    //EE.UHBA.1
    public void userHasBasicAuth()
    {
        Class<?> ownerType = User.class;
        boolean sessionUserNotNull = false;
        boolean sessionUserHasAuth = false;
        boolean eResult = false;
        userHasBasicAuthBase(ownerType, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    @Test
    //EE.UHBA.2
    public void userHasBasicAuthSessionUserNotNull()
    {
        Class<?> ownerType = User.class;
        boolean sessionUserNotNull = true;
        boolean sessionUserHasAuth = false;
        boolean eResult = false;
        userHasBasicAuthBase(ownerType, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    @Test
    //EE.UHBA.3
    public void userHasBasicAuthSessionUserNotNullAndHasAuth()
    {
        Class<?> ownerType = User.class;
        boolean sessionUserNotNull = true;
        boolean sessionUserHasAuth = true;
        boolean eResult = true;
        userHasBasicAuthBase(ownerType, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    @Test
    //EE.UHBA.4
    public void userHasBasicAuthOwnerIsGroup()
    {
        Class<?> ownerType = Group.class;
        boolean sessionUserNotNull = false;
        boolean sessionUserHasAuth = false;
        boolean eResult = false;
        userHasBasicAuthBase(ownerType, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    @Test
    //EE.UHBA.5
    public void userHasBasicAuthOwnerIsGroupAndSessionUserNotNull()
    {
        Class<?> ownerType = Group.class;
        boolean sessionUserNotNull = true;
        boolean sessionUserHasAuth = false;
        boolean eResult = false;
        userHasBasicAuthBase(ownerType, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    @Test
    //EE.UHBA.6
    public void userHasBasicAuthOwnerIsGroupAndSessionUserNotNullAndHasAuth()
    {
        Class<?> ownerType = Group.class;
        boolean sessionUserNotNull = true;
        boolean sessionUserHasAuth = true;
        boolean eResult = true;
        userHasBasicAuthBase(ownerType, sessionUserNotNull, sessionUserHasAuth, eResult);
    }

    private void equalsHashCodeBase(boolean isSameClass, boolean isSameId, boolean isSameEventName, boolean eResult)
    {
        Event event = Event.builder().id(5l).eventName("testEvent123").build();
        Object event2 = isSameClass ? Event.builder().id(isSameId ? event.getId() : event.getId() + 1).eventName(isSameEventName ? event.getEventName() : "notsame1").build() : new Group();
        assertEquals(eResult, event.equals(event2));
        assertEquals(eResult, event.hashCode() == event2.hashCode());
    }

    //E.EHC.1
    @Test
    public void equalsHashCode()
    {
        boolean isSameClass = true;
        boolean isSameId = true;
        boolean isSameEventName = true;
        boolean eResult = true;
        equalsHashCodeBase(isSameClass, isSameId, isSameEventName, eResult);
    }

    //E.EHC.2
    @Test
    public void equalsHashCodeEventNameIsNotSame()
    {
        boolean isSameClass = true;
        boolean isSameId = true;
        boolean isSameEventName = false;
        boolean eResult = false;
        equalsHashCodeBase(isSameClass, isSameId, isSameEventName, eResult);
    }

    //E.EHC.3
    @Test
    public void equalsHashCodeIdIsNotSame()
    {
        boolean isSameClass = true;
        boolean isSameId = false;
        boolean isSameEventName = true;
        boolean eResult = false;
        equalsHashCodeBase(isSameClass, isSameId, isSameEventName, eResult);
    }

    //E.EHC.4
    @Test
    public void equalsHashCodeClassIsNotSame()
    {
        boolean isSameClass = false;
        boolean isSameId = false;
        boolean isSameEventName = false;
        boolean eResult = false;
        equalsHashCodeBase(isSameClass, isSameId, isSameEventName, eResult);
    }
}
