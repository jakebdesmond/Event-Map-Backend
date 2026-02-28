package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.hateoas.Link;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class UserResourceTest
{
    //UR.C.1
    @Test
    public void constructorTest()
    {
        String username = "testUser123";
        User user = Mockito.mock(User.class);
        Mockito.when(user.getUsername()).thenReturn(username);
        UserResource userResource = new UserResource(user);

        //1 link comes from parent
        assertEquals(4, userResource.getLinks().size());

        Link eLink1 = new Link(String.format("/users/%s/events/attending", username), "events_attending");
        Link aLink1 = userResource.getLink(eLink1.getRel());
        assertEquals(eLink1.getHref(), aLink1.getHref());

        Link eLink2 = new Link(String.format("/users/%s/groups", username), "groups");
        Link aLink2 = userResource.getLink(eLink2.getRel());
        assertEquals(eLink2.getHref(), aLink2.getHref());

        Link eLink3 = new Link(String.format("/notifications/%s", username), "notifications");
        Link aLink3 = userResource.getLink(eLink3.getRel());
        assertEquals(eLink3.getHref(), aLink3.getHref());
    }

    private void toUserResourceListBase(int userCount)
    {
        List<User> userList = new ArrayList<>();
        for(long l = 0; l < userCount; l++)
        {
            User user = Mockito.mock(User.class);
            Mockito.when(user.getId()).thenReturn(l);
            userList.add(user);
        }
        List<UserResource> userResourceList = ((ArrayList<UserResource>)UserResource.toUserResourceList(userList));
        assertEquals(userList.size(), userResourceList.size());
        for(int i = 0; i < userCount; i++)
        {
            boolean match = false;
            User eUser = userList.get(i);
            for(int j = 0; j < userCount; j++)
            {
                User aUser = userResourceList.get(j).getUser();
                if (eUser.equals(aUser))
                {
                    match = true;
                    break;
                }
            }
            assertTrue(match);
        }
    }

    //UR.TURL.1
    @Test
    public void toUserList()
    {
        int userCount = 0;
        toUserResourceListBase(userCount);
    }

    //UR.TURL.2
    @Test
    public void toUserListUserCountIs1()
    {
        int userCount = 1;
        toUserResourceListBase(userCount);
    }

    //UR.TURL.3
    @Test
    public void toUserListUserCountIs2()
    {
        int userCount = 2;
        toUserResourceListBase(userCount);
    }
}
