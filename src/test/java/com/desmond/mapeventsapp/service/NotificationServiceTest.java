package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.configuration.AsyncConfig;
import com.desmond.mapeventsapp.persistence.dto.NotificationDto;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.Message;
import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.repository.*;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


@RunWith(SpringRunner.class)
@Import(AsyncConfig.class)
@ActiveProfiles("test")
public class NotificationServiceTest
{
    @TestConfiguration
    static class NotificationServiceTestConfiguration
    {
        @Bean
        public NotificationService notificationService()
        {
            return new NotificationService();
        }
    }

    @Autowired
    private NotificationService notificationService;

    @MockBean
    private NotificationRepository notificationRepository;

    @MockBean
    private EventRepository eventRepository;

    @MockBean
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PermissionService permissionService;

    @MockBean
    private AclPermissionEvaluator permissionEvaluator;

    @MockBean
    private MessageRepository messageRepository;

    @MockBean
    private MessageBoardRepository messageBoardRepository;

    private void createNotificationBase(String link, long relatedEntityId)
    {
        String sessionUserName = "sessionUser";
        User sessionUser = User.builder().username(sessionUserName).build();
        User userToNotify = sessionUser;
        Mockito.when(userService.findSessionUser()).thenReturn(sessionUser);
        String message = "test message";
        long notificationId = 72l;
        Date createDate = new Date();
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.SELF_GROUP_JOIN;
        Notification expectedNotification = Notification.builder()
                .id(notificationId).message(message)
                .user(userToNotify)
                .createDate(createDate)
                .isRead(false)
                .link(link)
                .notificationType(notificationType)
                .relatedEntityId(relatedEntityId)
                .build();
        Mockito.when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> {
            Notification notification = (Notification)i.getArguments()[0];
            //id is normally set by repository's save method
            notification.setId(notificationId);
            //create date needs to be the same as expected
            notification.setCreateDate(createDate);
            return notification;
        });

        Notification actualNotification = notificationService.createNotification(message, userToNotify, link, notificationType, relatedEntityId);
        assertEquals(expectedNotification, actualNotification);
    }

    //NS.CN.1
    @Test
    public void createNotificationSessionUserSameAsUserToNotify()
    {
        String link = null;
        Long relatedEntityId = -1l;
        createNotificationBase(link, relatedEntityId);
    }

    //NS.CN.2
    @Test
    public void createNotificationSessionUserNotSameAsUserToNotify()
    {
        String link = null;
        Long relatedEntityId = -1l;
        createNotificationBase(link, relatedEntityId);
    }

    //NS.CN.3
    @Test
    public void createNotificationWithLinkAndRelatedEntity()
    {
        String link = "/test/url";
        long relatedEntityId = 54l;
        createNotificationBase(link, relatedEntityId);
    }

    @Getter
    @Setter
    @NoArgsConstructor
    private static class HandleNotificationInteractionsResults
    {
        User sessionUser;
        User userToNotify;
        Notification existingNotification;
        Notification actualNotification;
    }

    // should probably create separate base methods for each NotificationTypes that use parent base method
    private HandleNotificationInteractionsResults handleNotificationInteractionsBase(Notification.NotificationTypes notificationType, boolean hasMatchingType,
                                                                                     boolean hasInteraction, boolean sessionUserIsUserToNotify)
    {
        String sessionUserName = "sessionUser";
        HandleNotificationInteractionsResults results = new HandleNotificationInteractionsResults();
        User sessionUser = Mockito.mock(User.class);
        List<Notification> sessionUserNotifications = new LinkedList<>();
        Mockito.when(sessionUser.getUsername()).thenReturn(sessionUserName);
        Mockito.when(sessionUser.getNotifications()).thenReturn(sessionUserNotifications);
        User userToNotify = sessionUser;
        if(!sessionUserIsUserToNotify)
        {
            String userToNotifyName = "userToNotify";
            userToNotify = Mockito.mock(User.class);
            List<Notification> notifyUserNotifications = new LinkedList<>();
            Mockito.when(sessionUser.getUsername()).thenReturn(userToNotifyName);
            Mockito.when(sessionUser.getNotifications()).thenReturn(notifyUserNotifications);
        }

        results.setSessionUser(sessionUser);
        Mockito.when(userService.findSessionUser()).thenReturn(sessionUser);
        results.setUserToNotify(userToNotify);

        String link = "/test/url";
        long relatedEntityId = 4;
        Notification existingNotification = Notification.builder()
                .message("test notification")
                .user(userToNotify)
                .createDate(new Date())
                .isRead(false)
                .link(hasInteraction ? link : "/another/test/url")
                .notificationType(hasMatchingType ? notificationType : Notification.NotificationTypes.NONE)
                .relatedEntityId(relatedEntityId)
                .build();
        results.setExistingNotification(existingNotification);
        List<Notification> userNotifications = new ArrayList<>();
        userNotifications.add(existingNotification);
        Mockito.when(userToNotify.getNotifications()).thenReturn(userNotifications);

        String originalText = sessionUserName;
        Notification actualNotification = notificationService.createNotification(originalText, userToNotify, link, notificationType, relatedEntityId);
        results.setActualNotification(actualNotification);
        // on interaction: notificationRepository.delete is ALWAYS called; notification message is changed
        Mockito.verify(notificationRepository, times(hasInteraction && hasMatchingType ? 1 : 0)).delete(results.getExistingNotification());

        return results;
    }

    //notification interactions
    //NS.HNI.1
    // logic is same for all notification types through this pathway, so we only need one test for all types
    @Test
    public void handleNotificationNoMatchingType()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.USER_ATTENDING_EVENT;
        boolean hasMatchingType = false;
        boolean hasInteraction = hasMatchingType && false;
        boolean sessionUserIsUserToNotify = false;
        handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);
    }

    //NS.HNI.2
    // logic is same for all notification types through this pathway, so we only need one test for all types
    @Test
    public void handleNotificationMatchingTypeNoInteraction()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.USER_ATTENDING_EVENT;
        boolean hasMatchingType = true;
        boolean hasInteraction = hasMatchingType && false;
        boolean sessionUserIsUserToNotify = false;
        handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);
    }

    //NS.HNI.3
    @Test
    public void handleNotificationMatchingTypeAndUAEInteraction()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.USER_ATTENDING_EVENT;
        boolean hasMatchingType = true;
        boolean hasInteraction = hasMatchingType && true;
        boolean sessionUserIsUserToNotify = false;

        Event event = Mockito.mock(Event.class);
        Mockito.when(eventRepository.findById(any())).thenReturn(Optional.of(event));
        List attendingUsers = Mockito.mock(List.class);
        Mockito.when(attendingUsers.size()).thenReturn(2);
        Mockito.when(event.getEventName()).thenReturn("testEvent");

        HandleNotificationInteractionsResults results = handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);

        String eNewNotificationMessage1 = NotificationTextBuilder.usersAreAttendingEventText(results.getSessionUser(), event);
        String eNewNotificationMessage2 = NotificationTextBuilder.usersAreAttendingEventText(results.getUserToNotify(), event);
        assertEquals(results.getActualNotification().getMessage(), eNewNotificationMessage1);
        assertNotEquals(results.getActualNotification().getMessage(), eNewNotificationMessage2);
    }

    //NS.HNI.4
    @Test
    public void handleNotificationMatchingTypeAndUAEInteractionSessionUserIsUserToNotify()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.USER_ATTENDING_EVENT;
        boolean hasMatchingType = true;
        boolean hasInteraction = true;
        boolean sessionUserIsUserToNotify = true;

        Event event = Mockito.mock(Event.class);
        Mockito.when(eventRepository.findById(any())).thenReturn(Optional.of(event));
        List attendingUsers = Mockito.mock(List.class);
        Mockito.when(attendingUsers.size()).thenReturn(2);
        Mockito.when(event.getEventName()).thenReturn("testEvent");

        HandleNotificationInteractionsResults results = handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);

        String eNewNotificationMessage1 = NotificationTextBuilder.usersAreAttendingEventText(results.getSessionUser(), event);
        String eNewNotificationMessage2 = NotificationTextBuilder.usersAreAttendingEventText(results.getUserToNotify(), event);
        assertEquals(results.getActualNotification().getMessage(), eNewNotificationMessage1);
        assertEquals(results.getActualNotification().getMessage(), eNewNotificationMessage2);
    }

    //NS.HNI.5
    @Test
    public void handleNotificationNoMatchingTypeRTM()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.REPLY_TO_MESSAGE;
        boolean hasMatchingType = false;
        boolean hasInteraction = false;
        boolean sessionUserIsUserToNotify = false;
        handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);
    }

    //NS.HNI.6
    @Test
    public void handleNotificationMatchingTypeNoInteractionRTM()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.REPLY_TO_MESSAGE;
        boolean hasMatchingType = true;
        boolean hasInteraction = false;
        boolean sessionUserIsUserToNotify = false;
        handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);
    }

    //NS.HNI.7
    @Test
    public void handleNotificationMatchingTypeAndRTMInteraction()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.REPLY_TO_MESSAGE;
        boolean hasMatchingType = true;
        boolean hasInteraction = true;
        boolean sessionUserIsUserToNotify = false;

        Message replyTo = Mockito.mock(Message.class);
        MessageBoard messageBoard = Mockito.mock(MessageBoard.class);
        Mockito.when(replyTo.getMessageBoard()).thenReturn(messageBoard);
        Mockito.when(messageBoard.findRepliesToMessage(any())).thenReturn(new LinkedList<>());
        Mockito.when(messageRepository.findById(any())).thenReturn(Optional.of(replyTo));

        HandleNotificationInteractionsResults results = handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);

        String eNewNotificationMessage1 = NotificationTextBuilder.usersRepliedToCommentText(results.getSessionUser(), replyTo);
        String eNewNotificationMessage2 = NotificationTextBuilder.usersRepliedToCommentText(results.getUserToNotify(), replyTo);
        assertEquals(results.getActualNotification().getMessage(), eNewNotificationMessage1);
        assertNotEquals(results.getActualNotification().getMessage(), eNewNotificationMessage2);
    }

    //NS.HNI.8
    @Test
    public void handleNotificationMatchingTypeAndRTMInteractionSessionUserIsUserToNotify()
    {
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.REPLY_TO_MESSAGE;
        boolean hasMatchingType = true;
        boolean hasInteraction = true;
        boolean sessionUserIsUserToNotify = true;

        Message replyTo = Mockito.mock(Message.class);
        MessageBoard messageBoard = Mockito.mock(MessageBoard.class);
        Mockito.when(replyTo.getMessageBoard()).thenReturn(messageBoard);
        Mockito.when(messageBoard.findRepliesToMessage(any())).thenReturn(new LinkedList<>());
        Mockito.when(messageRepository.findById(any())).thenReturn(Optional.of(replyTo));

        HandleNotificationInteractionsResults results = handleNotificationInteractionsBase(notificationType, hasMatchingType, hasInteraction, sessionUserIsUserToNotify);

        String eNewNotificationMessage1 = NotificationTextBuilder.usersRepliedToCommentText(results.getSessionUser(), replyTo);
        String eNewNotificationMessage2 = NotificationTextBuilder.usersRepliedToCommentText(results.getUserToNotify(), replyTo);
        assertEquals(results.getActualNotification().getMessage(), eNewNotificationMessage1);
        assertEquals(results.getActualNotification().getMessage(), eNewNotificationMessage2);
    }

    //NS.PN.1
    @Test
    public void patchNotification()
    {
        String message = "test message";
        String patchedMessage = "patched test message";
        boolean isRead = false;
        boolean patchedIsRead = true;
        User user = new User();
        user.setId(1l);
        user.setUsername("user");
        User unauthorizedUser = new User();
        unauthorizedUser.setId(2l);
        unauthorizedUser.setUsername("unauthorizedUser");
        long notificationId = 2l;
        Notification unpatchedNotification = Notification.builder().id(notificationId).message(message).user(user).createDate(new Date()).isRead(isRead).build();
        Notification patchedNotification = Notification.builder().id(notificationId).message(patchedMessage).user(user).createDate(unpatchedNotification.getCreateDate()).isRead(patchedIsRead).build();
        Mockito.when(notificationRepository.save(any(Notification.class))).thenReturn(patchedNotification);
        Notification actualNotification = notificationService.patchNotification(unpatchedNotification, new NotificationDto());
        assertEquals(actualNotification, patchedNotification);
    }

    private void createNotificationForUsersAsyncBase(int userCount) throws ExecutionException, InterruptedException, TimeoutException
    {
        List<User> usersToNotify = new LinkedList<>();
        for(int i = 0; i < userCount; i++)
        {
            User user = Mockito.mock(User.class);
            usersToNotify.add(user);
            Mockito.when(user.getId()).thenReturn(i + 0l);
            Mockito.when(user.getUsername()).thenReturn(String.format("user-%d", i));
            Mockito.when(user.getNotifications()).thenReturn(new LinkedList<>());
            Mockito.when(userRepository.findById(i + 0l)).thenReturn(Optional.of(user));
        }

        String message = "test message";
        String link = "/test/url";
        Notification.NotificationTypes notificationType = Notification.NotificationTypes.NONE;
        long relatedEntityId = 82l;
        Future<Boolean> future = notificationService.createNotificationForUsersAsync(message, usersToNotify, link, notificationType, relatedEntityId);
        // wait for up to 100 milliseconds
        boolean result = future.get(100, TimeUnit.MILLISECONDS);
        assertTrue(result);

        ArgumentCaptor<String> argumentCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(permissionService, times(userCount)).addPermissionForUser(Mockito.any(Notification.class), Mockito.any(BasePermission.class), argumentCaptor.capture());
        for(User user : usersToNotify)
        {
            assertTrue(argumentCaptor.getAllValues().contains(user.getUsername()));
        }
    }

    //NS.CNFUA.1
    @Test
    public void createNotificationForUsersAsyncZeroUsers() throws ExecutionException, InterruptedException, TimeoutException
    {
        createNotificationForUsersAsyncBase(0);
    }

    //NS.CNFUA.2
    @Test
    public void createNotificationForUsersAsyncOneUser() throws ExecutionException, InterruptedException, TimeoutException
    {
        createNotificationForUsersAsyncBase(1);
    }

    //NS.CNFUA.3
    @Test
    public void createNotificationForUsersAsyncTwoUsers() throws ExecutionException, InterruptedException, TimeoutException
    {
        createNotificationForUsersAsyncBase(2);
    }
}
