package com.desmond.mapeventsapp.util;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.Group;

/* This class contains frontend Strings
 */

public class FrontendUrlMapper
{
    // Event Strings
    public static String eventMessageBoardUrl(Event event)
    {
        return String.format("/map/event/%d/message-board", event.getId());
    }

    public static String eventAttendingUrl(Event event)
    {
        return String.format("/map/event/%d/attending", event.getId());
    }

    // Group Strings
    public static String groupUrl(Group group)
    {
        return String.format("/groups/%d", group.getId());
    }

    public static String groupJoinRequestUrl(Group group)
    {
        return String.format("/groups/%d/requests", group.getId());
    }

    public static String groupMessageBoardUrl(Group group)
    {
        return String.format("/groups/%d/message-board", group.getId());
    }

    public static String groupMembersUrl(Group group)
    {
        return String.format("/groups/%d/members", group.getId());
    }
}
