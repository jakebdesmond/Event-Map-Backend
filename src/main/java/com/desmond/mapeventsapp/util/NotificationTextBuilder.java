package com.desmond.mapeventsapp.util;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.Message;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.entity.messageboard.IMessageBoardOwner;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;

public class NotificationTextBuilder
{
    // Event notifications
    public static String userIsAttendingEventText(User user, Event event)
    {
        return String.format("User %s is attending event: %s", user.getUsername(), event.getEventName());
    }

    public static String usersAreAttendingEventText(User user, Event event)
    {
        return String.format("User %s and %d others are attending event: %s", user.getUsername(), event.getAttendingUsers().size() - 1, event.getEventName());
    }

    // Group notifications
    public static String userHasJoinedGroupText(Group group)
    {
        return String.format("You are now a member of the group: %s", group.getGroupName());
    }

    public static String userHasJoinedGroupText(User user, Group group)
    {
        return String.format("User %s has joined the group: %s", user.getUsername(), group.getGroupName());
    }

    public static String userRequestToJoinGroupText(User user, Group group)
    {
        return String.format("User %s has requested to join the group: %s", user.getUsername(), group.getGroupName());
    }

    public static String groupJoinApprovalText(Group group)
    {
        return String.format("Your request to join the group - %s - has been approved.", group.getGroupName());
    }

    public static String groupJoinDenialText(Group group)
    {
        return String.format("Your request to join the group - %s - has been denied.", group.getGroupName());
    }

    // MessageBoard notifications
    public static String userRepliedToCommentText(Message replyTo, MessageBoard messageBoard)
    {
        return String.format("User %s replied to your comment in: %s.", replyTo.getMessageOwner().getUsername(), messageBoard.getOwnerName());
    }

    public static String usersRepliedToCommentText(User user, Message replyTo)
    {
        return String.format("User %s and %d others replied to your comment in: %s.", user.getUsername(), replyTo.getMessageBoard().findRepliesToMessage(replyTo).size() - 1, replyTo.getMessageBoard().getOwnerName());
    }

    public static String userCommentedOnMessageBoard(IMessageBoardOwner mbOwner, User user)
    {
        String mbOwnerType = mbOwner instanceof Group ? "group" : (mbOwner instanceof Event ? "event" : "");
        return String.format("User %s commented on your %s: %s", user.getUsername(), mbOwnerType, mbOwner.ownerName());
    }
}
