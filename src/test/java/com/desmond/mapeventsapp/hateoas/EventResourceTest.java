package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.hateoas.Link;

import static org.mockito.ArgumentMatchers.any;

import static org.junit.Assert.assertEquals;

public class EventResourceTest
{
    private void constructorTestBase(boolean sessionUserNotNull, boolean sessionUserIsAttending)
    {
        long eventId = 8l;
        Event eventM = Mockito.mock(Event.class);
        Mockito.when(eventM.getId()).thenReturn(eventId);
        Mockito.when(eventM.userIsAttending(any(User.class))).thenReturn(sessionUserNotNull && sessionUserIsAttending);
        EventResource eventResource = new EventResource(eventM, sessionUserNotNull ? Mockito.mock(User.class) : null);

        assertEquals(sessionUserNotNull && sessionUserIsAttending, eventResource.isUserIsAttending());

        Link eLink1 = new Link(String.format("/events/%d/attending", eventId), "attending_users");
        Link aLink1 = eventResource.getLink(eLink1.getRel());
        assertEquals(eLink1, aLink1);

        Link eLink2 = new Link(String.format("/events/%d/owner", eventId), "owner");
        Link aLink2 = eventResource.getLink(eLink2.getRel());
        assertEquals(eLink2, aLink2);

        Link eLink3 = new Link(String.format("/events/%d/messageBoard", eventId), "message_board");
        Link aLink3 = eventResource.getLink(eLink3.getRel());
        assertEquals(eLink3, aLink3);
    }

    //ER.C.1
    @Test
    public void constructorTest()
    {
        boolean sessionUserNotNull = true;
        boolean sessionUserIsAttending = true;
        constructorTestBase(sessionUserNotNull, sessionUserIsAttending);
    }

    //ER.C.2
    @Test
    public void constructorTestSessionUserNotAttending()
    {
        boolean sessionUserNotNull = true;
        boolean sessionUserIsAttending = false;
        constructorTestBase(sessionUserNotNull, sessionUserIsAttending);
    }

    //ER.C.3
    @Test
    public void constructorTestSessionUserIsNull()
    {
        boolean sessionUserNotNull = false;
        boolean sessionUserIsAttending = true;
        constructorTestBase(sessionUserNotNull, sessionUserIsAttending);
    }
}
