package com.desmond.mapeventsapp.persistence.entity.messageboard;

import com.desmond.mapeventsapp.persistence.entity.Event;
import lombok.*;

import javax.persistence.Entity;
import javax.persistence.OneToOne;

@Entity
@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventMessageBoardManager extends MessageBoardManager
{
    @Builder
    public EventMessageBoardManager(Event event, MessageBoard messageBoard)
    {
        super(messageBoard);
        this.event = event;
    }

    @OneToOne(mappedBy = "messageBoardManager")
    private Event event;

    @Override
    public IMessageBoardOwner getOwner()
    {
        return event;
    }
}
