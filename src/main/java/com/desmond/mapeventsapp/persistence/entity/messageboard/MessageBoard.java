package com.desmond.mapeventsapp.persistence.entity.messageboard;

import com.desmond.mapeventsapp.hateoas.MessageNodeResource;
import com.desmond.mapeventsapp.hateoas.MessageResource;
import com.desmond.mapeventsapp.persistence.entity.IEntity;
import com.desmond.mapeventsapp.persistence.entity.Message;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import java.util.*;

@Entity
@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageBoard implements IEntity
{
    public enum PrivacyPolicies
    {
        PRIVATE,
        PUBLIC
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(updatable = false, nullable = false)
    private long id;

    @OneToOne(mappedBy = "messageBoard")
    @JsonIgnore
    @ToString.Exclude
    private MessageBoardManager messageBoardManager;

    private PrivacyPolicies privacyPolicy;

    @OneToMany(mappedBy = "messageBoard")
    @JsonIgnore
    @ToString.Exclude
    private List<Message> allMessages = new ArrayList<>();

    public Long getId()
    {
        return id;
    }

    @JsonIgnore
    public String getFrontendUrl()
    {
        return messageBoardManager.getOwner().messageBoardUrl();
    }

    @JsonIgnore
    public String getOwnerName()
    {
        return messageBoardManager.getOwner().ownerName();
    }

    public List<MessageNodeResource> createMessageNodeTree()
    {
        Map<Long, MessageNodeResource> messageNodeResourceMap = new HashMap<>();
        //loop through all messages and add messageNodes to the map if they don't exist already
        //if using a queue with while(queue not empty), it is possible to avoid the containsKey lookup and just remove the message from the queue after creation in createAndPut, but this works too
        for(Message message : allMessages)
        {
            if(!messageNodeResourceMap.containsKey(message.getId()))
            {
                createAndPut(messageNodeResourceMap, message);
            }
        }
        List<MessageNodeResource> tree = new ArrayList<>();
        for(MessageNodeResource messageNodeResource : messageNodeResourceMap.values())
        {
            if(messageNodeResource.getParent() == null)
            {
                tree.add(messageNodeResource);
            }
        }
        //sort tree by message date. sort all children by message date:
        MessageNodeResource.sortListByDateRecursively(tree);
        return tree;
    }

    public List<Message> findRepliesToMessage(Message message)
    {
        List<Message> replies = new LinkedList<>();
        for(Message replyCandidate : allMessages)
        {
            if(replyCandidate.getReplyTo() != null && replyCandidate.getReplyTo().equals(message))
            {
                replies.add(replyCandidate);
            }
        }
        return replies;
    }

    //will create a MessageNodeResource for the Message and put it in the map. will also recursively create parents.
    private static void createAndPut(Map<Long, MessageNodeResource> messageNodeResourceMap, Message message)
    {
        Message parentMessage = message.getReplyTo();
        MessageNodeResource parent = null;
        if(parentMessage != null)
        {
            if(!messageNodeResourceMap.containsKey(parentMessage.getId()))
            {
                createAndPut(messageNodeResourceMap, parentMessage);
            }
            parent = messageNodeResourceMap.get(parentMessage.getId());
        }
        MessageResource messageResource = new MessageResource(message);
        MessageNodeResource messageNodeResource = new MessageNodeResource(messageResource, parent, new ArrayList<>());
        if(parent != null)
        {
            parent.getChildren().add(messageNodeResource);
        }
        messageNodeResourceMap.put(message.getId(), messageNodeResource);
    }
}
