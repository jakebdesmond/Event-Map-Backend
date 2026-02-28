package com.desmond.mapeventsapp.persistence.entity.messageboard;

import com.desmond.mapeventsapp.persistence.entity.Group;
import lombok.*;

import javax.persistence.Entity;
import javax.persistence.OneToOne;

@Entity
@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMessageBoardManager extends MessageBoardManager
{
    @Builder
    public GroupMessageBoardManager(Group group, MessageBoard messageBoard)
    {
        super(messageBoard);
        this.group = group;
    }

    @OneToOne(mappedBy = "messageBoardManager")
    private Group group;

    @Override
    public IMessageBoardOwner getOwner()
    {
        return group;
    }
}
