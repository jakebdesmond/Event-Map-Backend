package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.configuration.AsyncConfig;
import com.desmond.mapeventsapp.persistence.dto.NotificationDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.IMessageBoardOwner;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.repository.*;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Resources;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import javax.validation.constraints.NotNull;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class NotificationService
{
    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MessageBoardRepository messageBoardRepository;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private AclPermissionEvaluator permissionEvaluator;

    public Notification createNotification(String message, @NotNull User userToNotify, String link,
                                           Notification.NotificationTypes notificationType, @Nullable Long relatedEntityId)
    {
        Notification notification = Notification.builder().
                message(message).
                user(userToNotify).
                createDate(new Date()).
                isRead(false).
                link(link).
                notificationType(notificationType).
                relatedEntityId(relatedEntityId).
                build();
        handleNotificationInteractions(notification, userToNotify);
        notificationRepository.save(notification);
        permissionService.addPermissionForUser(notification, BasePermission.ADMINISTRATION, userToNotify.getUsername());
        return notification;
    }

    @Async(AsyncConfig.DELEGATING_SECURITY_CONTEXT_ASYNC_TASK_EXECUTOR)
    // i believe explicit Propagation.REQUIRES_NEW is redundant in an async method, but whatever
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompletableFuture<Boolean> createNotificationForUsersAsync(String message, @NotNull Iterable<User> users, String link,
                                                                      Notification.NotificationTypes notificationType, @Nullable Long relatedEntityId)
    {
        for(User userWithOnlyId : users)
        {
            // opens up a new hibernate session in the context of this asynchronous transaction
            // since we use lazy fetching and hibernate sessions/spring transactions are not inherited by async threads
            User user = userRepository.findById(userWithOnlyId.getId()).orElse(null);
            createNotification(message, user, link, notificationType, relatedEntityId);
        }
        return CompletableFuture.completedFuture(true);
    }

    private void handleNotificationInteractions(Notification notification, User userToNotify)
    {
        // some interactions require that existing notifications be destroyed
        // what if a notification interacts with more than one other? need to be mindful of this when creating interactions
        List<Notification> notificationsToDelete = new LinkedList<>();
        String newNotificationMessage = null;
        User sessionUser = userService.findSessionUser();

        for(Notification userNotification : userToNotify.getNotifications())
        {
            if(notification.getNotificationType() == userNotification.getNotificationType() && notification.getLink().equals(userNotification.getLink()))
            {
                try
                {
                    switch(notification.getNotificationType())
                    {
                        case USER_ATTENDING_EVENT:
                            Event event = eventRepository.findById(notification.getRelatedEntityId()).orElseThrow(EntityNotFoundException::new);
                            notificationsToDelete.add(userNotification);
                            newNotificationMessage = NotificationTextBuilder.usersAreAttendingEventText(sessionUser, event);
                            break;

                        case REPLY_TO_MESSAGE:
                            Message replyTo = messageRepository.findById(notification.getRelatedEntityId()).orElseThrow(EntityNotFoundException::new);
                            notificationsToDelete.add(userNotification);
                            newNotificationMessage = NotificationTextBuilder.usersRepliedToCommentText(sessionUser, replyTo);
                            break;

                        case GROUP_MESSAGE:
                        case EVENT_MESSAGE:
                            MessageBoard mb = messageBoardRepository.findById(notification.getRelatedEntityId()).orElseThrow(EntityNotFoundException::new);
                            notificationsToDelete.add(userNotification);
                            newNotificationMessage = NotificationTextBuilder.userCommentedOnMessageBoard(mb.getMessageBoardManager().getOwner(), sessionUser);
                            break;
                    }
                }
                catch (EntityNotFoundException e)
                {
                    // the incoming notification's relatedEntity has been destroyed; create notification anyway
                }
            }
        }

        if(newNotificationMessage != null)
        {
            notification.setMessage(newNotificationMessage);
        }
        for(Notification notificationToDelete : notificationsToDelete)
        {
            userToNotify.getNotifications().remove(notificationToDelete);
            notificationRepository.delete(notificationToDelete);
        }
    }

    @PreAuthorize("hasPermission(#notification, 'WRITE') or hasPermission(#notification, 'ADMINISTRATION')")
    public Notification patchNotification(Notification notification, NotificationDto dto)
    {
        notification.patchWithDto(dto);
        return notificationRepository.save(notification);
    }

    @PreAuthorize("hasPermission(#notification, 'WRITE') or hasPermission(#notification, 'ADMINISTRATION')")
    public void deleteNotification(Notification notification)
    {
        notificationRepository.delete(notification);
    }

    public Notification findById(long id)
    {
        return notificationRepository.findById(id).orElse(null);
    }

    public Iterable<Notification> findUserNotifications(User user)
    {
        return notificationRepository.findByUser(user);
    }

    public Resources<Notification> createNotificationResourcesWithAcl(Iterable<Notification> notifications)
    {
        List<Notification> notificationsAuthorized = new ArrayList<>();
        for(Notification notification : notifications)
        {
            if(permissionEvaluator.hasPermission(SecurityContextHolder.getContext().getAuthentication(), notification, BasePermission.READ) || permissionEvaluator.hasPermission(SecurityContextHolder.getContext().getAuthentication(), notification, BasePermission.ADMINISTRATION))
            {
                notificationsAuthorized.add(notification);
            }
        }
        return new Resources<>(notificationsAuthorized);
    }
}
