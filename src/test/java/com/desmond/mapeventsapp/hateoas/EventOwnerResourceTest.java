package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.hateoas.Link;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class EventOwnerResourceTest
{
    //EOR.FEO.1
    @Test
    public void fromEventOwner()
    {
        String username = "testUser123";
        User userOwner = Mockito.mock(User.class);
        Mockito.when(userOwner.getUsername()).thenReturn(username);
        EventOwnerResource eventOwnerResource = EventOwnerResource.fromEventOwner(userOwner, null);
        Link eLink = new Link(String.format("/users/%s/events/owned", username), "events_owned");
        Link aLink = eventOwnerResource.getLink(eLink.getRel());
        assertEquals(eLink.getHref(), aLink.getHref());
    }

    //EOR.FEO.2
    @Test
    public void fromEventOwnerOwnerIsGroup()
    {
        long groupId = 5l;
        Group groupOwner = Mockito.mock(Group.class);
        Mockito.when(groupOwner.getId()).thenReturn(groupId);
        EventOwnerResource eventOwnerResource = EventOwnerResource.fromEventOwner(groupOwner, null);
        Link eLink = new Link(String.format("/groups/%d/events", groupId), "events_owned");
        Link aLink = eventOwnerResource.getLink(eLink.getRel());
        assertEquals(eLink.getHref(), aLink.getHref());
    }
}
