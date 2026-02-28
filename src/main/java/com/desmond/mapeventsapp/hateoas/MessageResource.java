package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.controller.MessageBoardController;
import com.desmond.mapeventsapp.persistence.entity.Message;
import lombok.Getter;
import org.springframework.hateoas.ResourceSupport;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.hateoas.mvc.ControllerLinkBuilder.linkTo;

@Getter
public class MessageResource extends ResourceSupport
{
    private final Message message;
    private final String username;

    public MessageResource(final Message message)
    {
        this.message = message;
        this.username = message.getMessageOwner().getUsername();
    }

    public static Iterable<MessageResource> toMessageResources(Iterable<Message> messages)
    {
        List<MessageResource> messageResources = new ArrayList<>();
        for(Message message: messages)
        {
            MessageResource messageResource = new MessageResource(message);
            messageResources.add(messageResource);
        }
        return messageResources;
    }
}
