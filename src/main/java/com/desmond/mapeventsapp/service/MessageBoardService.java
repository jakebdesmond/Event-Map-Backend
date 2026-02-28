package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.hateoas.MessageNodeResource;
import com.desmond.mapeventsapp.persistence.dto.MessageDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.net.URL;
import java.util.*;

@Service
public class MessageBoardService
{
    @Autowired
    private MessageBoardRepository messageBoardRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private NotificationService notificationService;

    public MessageBoard findById(long id) throws EntityNotFoundException
    {
        MessageBoard messageBoard = messageBoardRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        return messageBoard;
    }

    //I don't think I should be allowing everyone who can read messages to write messages
    @PreAuthorize("hasPermission(#messageBoard, 'READ') or hasPermission(#messageBoard, 'ADMINISTRATION') or #messageBoard.privacyPolicy == T(com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard.PrivacyPolicies).PUBLIC")
    @Transactional
    public Message createMessage(@Valid MessageDto messageDto, @NotNull MessageBoard messageBoard, @NotNull User sessionUser) throws EntityNotFoundException
    {
        Message replyTo = messageDto.isReply() ? messageRepository.findById(messageDto.getReplyToId()).orElseThrow(EntityNotFoundException::new) : null;
        Date postDate = new Date();
        Message message = new Message(messageDto, postDate, messageBoard, sessionUser, replyTo);
        message = messageRepository.save(message);
        permissionService.addParentAclForEntity(message, messageBoard);
        handleMessageNotifications(message, messageBoard, sessionUser);
        return message;
    }

    @PreAuthorize("hasPermission(#messageBoard, 'READ') or hasPermission(#messageBoard, 'ADMINISTRATION') or #messageBoard.privacyPolicy == T(com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard.PrivacyPolicies).PUBLIC")
    public List<MessageNodeResource> createTreeForMessageBoard(MessageBoard messageBoard)
    {
        return messageBoard.createMessageNodeTree();
    }

    // handles creation of notifications that should be generated when a message is created
    private void handleMessageNotifications(Message message, MessageBoard messageBoard, User sessionUser)
    {
        if(message.isReply())
        {
            // notify owner of root message:
            if(!sessionUser.equals(message.getReplyTo().getMessageOwner()))
            {
                String notificationText = NotificationTextBuilder.userRepliedToCommentText(message.getReplyTo(), messageBoard);
                String url = messageBoard.getFrontendUrl();
                //notify user that their message is getting replied to
                notificationService.createNotification(notificationText, message.getReplyTo().getMessageOwner(), url, Notification.NotificationTypes.REPLY_TO_MESSAGE, message.getReplyTo().getId());
            }
        }
        else
        {
            if(messageBoard.getMessageBoardManager().getOwner() instanceof Event)
            {
                // notify owner of the event if the owner is a User
                // how to handle notifications for Group owners?
                Event event = (Event)messageBoard.getMessageBoardManager().getOwner();
                if(event.getOwner() instanceof User)
                {
                    User eventOwner = (User)event.getOwner();
                    // user does not need a notification for their own message
                    if(!sessionUser.equals(eventOwner))
                    {
                        String notificationText = NotificationTextBuilder.userCommentedOnMessageBoard(event, sessionUser);
                        String url = messageBoard.getFrontendUrl();
                        notificationService.createNotification(notificationText, eventOwner, url, Notification.NotificationTypes.EVENT_MESSAGE, messageBoard.getId());
                    }
                }
            }
            else if(messageBoard.getMessageBoardManager().getOwner() instanceof Group)
            {
                Group group = (Group)messageBoard.getMessageBoardManager().getOwner();
                List<User> members = (List)GroupUser.toUserList(group.getMembers());
                // dont include sessionUser in list
                User toRemove = null;
                for(User member : members)
                {
                    if(sessionUser.equals(member))
                    {
                        toRemove = member;
                        break;
                    }
                }
                if(toRemove != null)
                {
                    members.remove(toRemove);
                }
                String notificationText = NotificationTextBuilder.userCommentedOnMessageBoard(group, sessionUser);
                String url = messageBoard.getFrontendUrl();
                notificationService.createNotificationForUsersAsync(notificationText, members, url, Notification.NotificationTypes.GROUP_MESSAGE, messageBoard.getId());
            }
        }
    }
}
