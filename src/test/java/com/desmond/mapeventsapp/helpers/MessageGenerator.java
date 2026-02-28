package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.hateoas.MessageNodeResource;
import com.desmond.mapeventsapp.hateoas.MessageResource;
import com.desmond.mapeventsapp.persistence.dto.MessageDto;
import com.desmond.mapeventsapp.persistence.entity.Message;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.apache.commons.lang3.RandomStringUtils;
import org.mockito.Mockito;

import java.util.Date;
import java.util.List;

public class MessageGenerator
{
    public static MessageDto generateMessageDto()
    {
        String text = RandomStringUtils.randomAlphabetic(10);
        MessageDto dto = new MessageDto(text, false, 0l);
        return dto;
    }

    public static Message createMockMessage(String ownerUsername, long messageId, Message parent)
    {
        Message message = Mockito.mock(Message.class);
        User messageOwner = Mockito.mock(User.class);
        Mockito.when(messageOwner.getUsername()).thenReturn(ownerUsername);
        Mockito.when(message.getMessageOwner()).thenReturn(messageOwner);
        Mockito.when(message.getId()).thenReturn(messageId);
        Mockito.when(message.getDate()).thenReturn(new Date());
        Mockito.when(message.getReplyTo()).thenReturn(parent);
        return message;
    }

    public static Message createMessage(String ownerUsername, long messageId, Message parent, MessageBoard messageBoard)
    {
        Message message = createMessage(ownerUsername, messageId, parent);
        message.setMessageBoard(messageBoard);
        return message;
    }

    public static Message createMessage(String ownerUsername, long messageId, Message parent)
    {
        User messageOwner = Mockito.mock(User.class);
        Mockito.when(messageOwner.getUsername()).thenReturn(ownerUsername);
        Message message = new Message();
        message.setReplyTo(parent);
        message.setMessageOwner(messageOwner);
        message.setId(messageId);
        message.setText(String.format("message text for message with id %d", messageId));
        return message;
    }

    public static MessageResource createMessageResource(String ownerUsername, long messageId, Message parent)
    {
        Message message = createMessage(ownerUsername, messageId, parent);
        MessageResource messageResource = new MessageResource(message);
        return messageResource;
    }

    public static MessageNodeResource createMessageNodeResource(String ownerUsername, long messageId, MessageNodeResource parent, List<MessageNodeResource> children)
    {
        Message messageParent = (parent != null && parent.getMessageResource() != null) ? parent.getMessageResource().getMessage() : null;
        MessageResource messageResource = createMessageResource(ownerUsername, messageId, messageParent);
        MessageNodeResource messageNodeResource = new MessageNodeResource(messageResource, parent, children);
        return messageNodeResource;
    }
}
