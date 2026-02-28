package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.helpers.GroupUserGenerator;
import com.desmond.mapeventsapp.persistence.dto.MessageDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.GroupMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoardManager;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.persistence.EntityNotFoundException;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

@RunWith(SpringRunner.class)
@ActiveProfiles("test")
public class MessageBoardServiceTest
{
    @Autowired
    private MessageBoardService messageBoardService;

    @MockBean
    private MessageBoardRepository messageBoardRepository;

    @MockBean
    private MessageRepository messageRepository;

    @MockBean
    private PermissionService permissionService;

    @MockBean
    private AclPermissionEvaluator permissionEvaluator;

    @MockBean
    private NotificationService notificationService;

    @TestConfiguration
    static class MessageBoardServiceTestConfiguration
    {
        @Bean
        public MessageBoardService messageBoardService()
        {
            return new MessageBoardService();
        }
    }

    //findById

    //MBS.FBI.1
    @Test
    public void findById() throws EntityNotFoundException
    {
        long id = 3l;
        MessageBoard eMessageBoard = new MessageBoard();
        eMessageBoard.setId(id);
        Mockito.when(messageBoardRepository.findById(id)).thenReturn(Optional.of(eMessageBoard));
        MessageBoard aMessageBoard = messageBoardService.findById(id);
        assertEquals(eMessageBoard, aMessageBoard);
    }

    //MBS.FBI.2
    @Test(expected = EntityNotFoundException.class)
    public void findByIdMessageBoardDoesNotExist() throws EntityNotFoundException
    {
        long id = 3l;
        messageBoardService.findById(id);
    }

    //MBS.C.1
    @Test
    public void createMessageIsNotReplyOwnerIsUserOwnedEvent()
    {
        String eText = "message test";
        MessageDto dto = new MessageDto(eText, false, 0);
        Message eMessage = new Message();
        MessageBoard messageBoardM = Mockito.mock(MessageBoard.class);
        Mockito.when(messageBoardM.getFrontendUrl()).thenReturn("test/url");
        Mockito.when(messageBoardM.getId()).thenReturn(852l);
        EventMessageBoardManager mbm = Mockito.mock(EventMessageBoardManager.class);
        Mockito.when(messageBoardM.getMessageBoardManager()).thenReturn(mbm);

        Event eventM = Mockito.mock(Event.class);
        Mockito.when(mbm.getOwner()).thenReturn(eventM);
        Mockito.when(eventM.getEventName()).thenReturn("testEvent");

        User eventOwnerM = Mockito.mock(User.class);
        Mockito.when(eventM.getOwner()).thenReturn(eventOwnerM);

        User userM = Mockito.mock(User.class);
        Mockito.when(userM.getUsername()).thenReturn("testUser");
        eMessage.setText(eText);
        eMessage.setMessageBoard(messageBoardM);
        eMessage.setMessageOwner(userM);
        Mockito.when(messageRepository.save(any(Message.class))).thenReturn(eMessage);
        Message aMessage = messageBoardService.createMessage(dto, messageBoardM, userM);
        assertEquals(eMessage, aMessage);
        Mockito.verify(notificationService).createNotification(NotificationTextBuilder.userCommentedOnMessageBoard(eventM, userM), eventOwnerM,
                messageBoardM.getFrontendUrl(), Notification.NotificationTypes.EVENT_MESSAGE, messageBoardM.getId());
    }

    //MBS.C.2
    @Test
    public void createMessageIsReplyToSelf()
    {
        String eText = "message test";
        long replyToId = 1l;
        MessageBoard mockMessageBoard = Mockito.mock(MessageBoard.class);
        Mockito.when(mockMessageBoard.getFrontendUrl()).thenReturn("test/url");
        Mockito.when(mockMessageBoard.getOwnerName()).thenReturn("owner");
        User mockUser = Mockito.mock(User.class);
        Mockito.when(mockUser.getUsername()).thenReturn("owner");
        MessageDto dto = new MessageDto(eText, true, replyToId);
        Message rootMessage = new Message();
        rootMessage.setMessageOwner(mockUser);
        rootMessage.setId(replyToId);
        Message eMessage = new Message();
        eMessage.setText(eText);
        eMessage.setReplyTo(rootMessage);
        Mockito.when(messageRepository.findById(replyToId)).thenReturn(Optional.of(rootMessage));
        Mockito.when(messageRepository.save(any(Message.class))).thenReturn(eMessage);
        Message aMessage = messageBoardService.createMessage(dto, mockMessageBoard, mockUser);
        assertEquals(eMessage, aMessage);
        // assert that no notification was created
        Mockito.verify(notificationService, Mockito.times(0)).createNotification(any(), any(), any(), any(), any());

    }

    //MBS.C.3
    @Test(expected = EntityNotFoundException.class)
    public void createMessageIsReplyAndReplyDoesNotExist()
    {
        String eText = "message test";
        MessageDto dto = new MessageDto(eText, true, 0);
        Message eMessage = new Message();
        eMessage.setText(eText);
        Mockito.when(messageRepository.save(any(Message.class))).thenReturn(eMessage);
        Message aMessage = messageBoardService.createMessage(dto, Mockito.mock(MessageBoard.class), Mockito.mock(User.class));
        assertEquals(eMessage, aMessage);
    }

    //MBS.C.4
    @Test
    public void createMessageIsReplyToOtherUser()
    {
        String eText = "message test";
        long replyToId = 1l;
        MessageBoard mockMessageBoard = Mockito.mock(MessageBoard.class);
        Mockito.when(mockMessageBoard.getId()).thenReturn(482l);
        Mockito.when(mockMessageBoard.getFrontendUrl()).thenReturn("test/url");
        Mockito.when(mockMessageBoard.getOwnerName()).thenReturn("owner");
        User mockUser = Mockito.mock(User.class);
        User rootOwner = Mockito.mock(User.class);
        Mockito.when(rootOwner.getUsername()).thenReturn("owner");
        MessageDto dto = new MessageDto(eText, true, replyToId);
        Message rootMessage = new Message();
        rootMessage.setMessageOwner(rootOwner);
        rootMessage.setId(replyToId);
        Message eMessage = new Message();
        eMessage.setText(eText);
        eMessage.setReplyTo(rootMessage);
        Mockito.when(messageRepository.findById(replyToId)).thenReturn(Optional.of(rootMessage));
        Mockito.when(messageRepository.save(any(Message.class))).thenReturn(eMessage);
        Message aMessage = messageBoardService.createMessage(dto, mockMessageBoard, mockUser);
        assertEquals(eMessage, aMessage);
        // assert that notification was created
        Mockito.verify(notificationService).createNotification(NotificationTextBuilder.userRepliedToCommentText(rootMessage, mockMessageBoard), rootMessage.getMessageOwner(),
                mockMessageBoard.getFrontendUrl(), Notification.NotificationTypes.REPLY_TO_MESSAGE, replyToId);
    }

    //MBS.C.5
    @Test
    public void createMessageIsNotReplyOwnerIsGroupOwnedEvent()
    {
        String eText = "message test";
        MessageDto dto = new MessageDto(eText, false, 0);
        Message eMessage = new Message();
        MessageBoard messageBoardM = Mockito.mock(MessageBoard.class);
        Mockito.when(messageBoardM.getFrontendUrl()).thenReturn("test/url");
        Mockito.when(messageBoardM.getId()).thenReturn(852l);
        EventMessageBoardManager mbm = Mockito.mock(EventMessageBoardManager.class);
        Mockito.when(messageBoardM.getMessageBoardManager()).thenReturn(mbm);

        Event eventOwnerM = Mockito.mock(Event.class);
        Mockito.when(mbm.getOwner()).thenReturn(eventOwnerM);
        Mockito.when(eventOwnerM.getOwner()).thenReturn(Mockito.mock(Group.class));

        User userM = Mockito.mock(User.class);
        Mockito.when(userM.getUsername()).thenReturn("testUser");
        eMessage.setText(eText);
        eMessage.setMessageBoard(messageBoardM);
        eMessage.setMessageOwner(userM);
        Mockito.when(messageRepository.save(any(Message.class))).thenReturn(eMessage);
        Message aMessage = messageBoardService.createMessage(dto, messageBoardM, userM);
        assertEquals(eMessage, aMessage);
        Mockito.verify(notificationService, Mockito.times(0)).createNotification(any(), any(),
                any(), any(), any());
    }

    //MBS.C.6
    @Test
    public void createMessageIsNotReplyOwnerIsGroup()
    {
        User userM = Mockito.mock(User.class);
        Mockito.when(userM.getUsername()).thenReturn("testUser");

        String eText = "message test";
        MessageDto dto = new MessageDto(eText, false, 0);
        Message eMessage = new Message();
        MessageBoard messageBoardM = Mockito.mock(MessageBoard.class);
        Mockito.when(messageBoardM.getFrontendUrl()).thenReturn("test/url");
        Mockito.when(messageBoardM.getId()).thenReturn(852l);
        GroupMessageBoardManager mbm = Mockito.mock(GroupMessageBoardManager.class);
        Mockito.when(messageBoardM.getMessageBoardManager()).thenReturn(mbm);
        Group groupM = Mockito.mock(Group.class);
        Mockito.when(mbm.getOwner()).thenReturn(groupM);
        List<GroupUser> groupUserList = GroupUserGenerator.generateGroupUsers(userM, groupM);
        Mockito.when(groupM.getMembers()).thenReturn(groupUserList);

        eMessage.setText(eText);
        eMessage.setMessageBoard(messageBoardM);
        eMessage.setMessageOwner(userM);
        Mockito.when(messageRepository.save(any(Message.class))).thenReturn(eMessage);
        Message aMessage = messageBoardService.createMessage(dto, messageBoardM, userM);
        assertEquals(eMessage, aMessage);
        Mockito.verify(notificationService).createNotificationForUsersAsync(any(), any(),
                any(), any(), any());
    }
}
