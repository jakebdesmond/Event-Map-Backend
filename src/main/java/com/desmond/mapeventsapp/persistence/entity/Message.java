package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.persistence.dto.MessageDto;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@EqualsAndHashCode(of={"id", "text", "date"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Message implements IEntity
{
    public Message(MessageDto messageDto, Date date, MessageBoard messageBoard, User messageOwner, Message replyTo)
    {
        this.text = messageDto.getText();
        this.date = date;
        this.messageBoard = messageBoard;
        this.messageOwner = messageOwner;
        this.replyTo = replyTo;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(updatable = false, nullable = false)
    private long id;

    @Column(nullable = false)
    private String text;

    @ManyToOne
    @JoinColumn(nullable = false, name = "messageBoardId")
    @JsonIgnore
    @ToString.Exclude
    private MessageBoard messageBoard;

    @ManyToOne
    @JoinColumn(nullable = false, name = "messageOwner")
    @JsonIgnore
    private User messageOwner;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date date;

    @ManyToOne
    @JoinColumn(name = "replyTo")
    @JsonIgnore
    private Message replyTo;

    public Long getId()
    {
        return id;
    }

    public boolean isReply()
    {
        return replyTo != null;
    }
}
