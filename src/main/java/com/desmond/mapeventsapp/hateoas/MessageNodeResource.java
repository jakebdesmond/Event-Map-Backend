package com.desmond.mapeventsapp.hateoas;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.*;

@EqualsAndHashCode(of = {"messageResource"})
@ToString
@Data
public class MessageNodeResource
{
    private MessageResource messageResource;
    @ToString.Exclude
    @JsonIgnore
    private MessageNodeResource parent;
    private List<MessageNodeResource> children;

    public MessageNodeResource(MessageResource messageResource, MessageNodeResource parent, List<MessageNodeResource> children)
    {
        this.messageResource = messageResource;
        this.parent = parent;
        this.children = children;
    }

    public static void sortListByDateRecursively(List<MessageNodeResource> messageNodeResources)
    {
        for(int i = 0; i < messageNodeResources.size() - 1; i++)
        {
            for(int j = i + 1; j < messageNodeResources.size(); j++)
            {
                MessageNodeResource low = messageNodeResources.get(i);
                MessageNodeResource high = messageNodeResources.get(j);

                Date lowDate = low.getMessageResource().getMessage().getDate();
                Date highDate = high.getMessageResource().getMessage().getDate();

                if(lowDate.after(highDate))
                {
                    messageNodeResources.set(i, high);
                    messageNodeResources.set(j, low);
                }
            }
        }
        for(MessageNodeResource mnr : messageNodeResources)
        {
            sortListByDateRecursively(mnr.getChildren());
        }
    }
}
