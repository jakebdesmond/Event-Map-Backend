package com.desmond.mapeventsapp.persistence.entity.messageboard;

import lombok.*;

import javax.persistence.*;

/* Serves as an intermediate DB table between MessageBoard and the many Entities that own a MessageBoard
 * Cannot use a generic type to store the owner type because JPA needs the generic type at compile time
 */

@Entity
@Data
@EqualsAndHashCode(of={"id"})
@NoArgsConstructor
@AllArgsConstructor
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class MessageBoardManager
{
    public MessageBoardManager(MessageBoard messageBoard)
    {
        this.messageBoard = messageBoard;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(updatable = false, nullable = false)
    private long id;

    @OneToOne(cascade = {CascadeType.ALL})
    @JoinColumn(name = "messageBoardId", referencedColumnName = "id")
    private MessageBoard messageBoard;

    public abstract IMessageBoardOwner getOwner();
}
