package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.hateoas.MessageNodeResource;
import com.desmond.mapeventsapp.helpers.MessageGenerator;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MessageBoardTest
{
    /*createMessageNodeTree notes:
       dote sorting is out of scope because it has explicit testing already
     */

    private boolean mnrListContainsMessages(List<MessageNodeResource> mnrList, List<Message> messageList)
    {
        if(mnrList.size() != messageList.size())
        {
            return false;
        }

        Map<Message, Boolean> messageFoundMap = new HashMap<>();
        for(Message message : messageList)
        {
            messageFoundMap.put(message, false);
        }

        for(MessageNodeResource mnr : mnrList)
        {
            for(Message message : messageList)
            {
                if(mnr.getMessageResource().getMessage().getId() == message.getId())
                {
                    messageFoundMap.put(message, true);
                }
            }
        }

        for(Message message : messageList)
        {
            if(!messageFoundMap.get(message))
            {
                return false;
            }
        }

        return true;
    }

    //MBS.CTFMB.1
    @Test
    public void createMessageNodeTree()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();
        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();
        assertEquals(0, mnrTree.size());
    }

    //MBS.CTFMB.2
    @Test
    public void createMessageNodeTreeCountIs1()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();

        Message m1 = MessageGenerator.createMockMessage("m1Ownerr", 1l, null);
        allMessages.add(m1);

        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();

        assertEquals(1, mnrTree.size());
    }

    //MBS.CTFMB.3
    @Test
    public void createMessageNodeTreeCountIs2And2Roots()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();

        Message m1 = MessageGenerator.createMockMessage("m1Ownerr", 1l, null);
        allMessages.add(m1);

        Message m2 = MessageGenerator.createMockMessage("m2Ownerr", 2l, null);
        allMessages.add(m2);

        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();

        //need to make sure contents of tree are correct
        assertEquals(2, mnrTree.size());
        assertTrue(mnrListContainsMessages(mnrTree, allMessages));
    }

    //MBS.CTFMB.4
    @Test
    public void createMessageNodeTreeCountIs2And1RootAnd1Leaf()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();
        List<Message> rootMessages = new ArrayList<>();
        List<Message> m1Replies = new ArrayList<>();

        Message m1 = MessageGenerator.createMockMessage("m1Ownerr", 1l, null);
        allMessages.add(m1);
        rootMessages.add(m1);

        Message m2 = MessageGenerator.createMockMessage("m2Ownerr", 2l, m1);
        allMessages.add(m2);
        m1Replies.add(m2);

        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();

        //need to make sure contents of tree are correct
        assertEquals(1, mnrTree.size());
        assertTrue(mnrListContainsMessages(mnrTree, rootMessages));

        List<MessageNodeResource> mnrM1Replies = mnrTree.get(0).getChildren();
        assertTrue(mnrListContainsMessages(mnrM1Replies, m1Replies));
    }

    //MBS.CTFMB.5
    @Test
    public void createMessageNodeTreeCountIs3And3Roots()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();

        Message m1 = MessageGenerator.createMockMessage("m1Ownerr", 1l, null);
        allMessages.add(m1);

        Message m2 = MessageGenerator.createMockMessage("m2Ownerr", 2l, null);
        allMessages.add(m2);

        Message m3 = MessageGenerator.createMockMessage("m3Ownerr", 3l, null);
        allMessages.add(m3);

        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();

        //need to make sure contents of tree are correct
        assertEquals(3, mnrTree.size());
        assertTrue(mnrListContainsMessages(mnrTree, allMessages));
    }

    //MBS.CTFMB.6
    @Test
    public void createMessageNodeTreeCountIs3And2RootsAnd1Leaf()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();
        List<Message> rootMessages = new ArrayList<>();
        List<Message> m1Replies = new ArrayList<>();

        Message m1 = MessageGenerator.createMockMessage("m1Ownerr", 1l, null);
        allMessages.add(m1);
        rootMessages.add(m1);

        Message m2 = MessageGenerator.createMockMessage("m2Ownerr", 2l, m1);
        allMessages.add(m2);
        m1Replies.add(m2);

        Message m3 = MessageGenerator.createMockMessage("m3Ownerr", 3l, null);
        allMessages.add(m3);
        rootMessages.add(m3);

        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();

        //need to make sure contents of tree are correct
        assertEquals(2, mnrTree.size());
        assertTrue(mnrListContainsMessages(mnrTree, rootMessages));

        List<MessageNodeResource> mnrM1Replies = mnrTree.get(0).getChildren();
        assertTrue(mnrListContainsMessages(mnrM1Replies, m1Replies));
    }

    //MBS.CTFMB.7
    @Test
    public void createMessageNodeTreeCountIs3And1RootsAnd2Leaf()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();
        List<Message> rootMessages = new ArrayList<>();
        List<Message> m1Replies = new ArrayList<>();

        Message m1 = MessageGenerator.createMockMessage("m1Ownerr", 1l, null);
        allMessages.add(m1);
        rootMessages.add(m1);

        Message m2 = MessageGenerator.createMockMessage("m2Ownerr", 2l, m1);
        allMessages.add(m2);
        m1Replies.add(m2);

        Message m3 = MessageGenerator.createMockMessage("m3Ownerr", 3l, m1);
        allMessages.add(m3);
        m1Replies.add(m3);

        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();

        //need to make sure contents of tree are correct
        assertEquals(1, mnrTree.size());
        assertTrue(mnrListContainsMessages(mnrTree, rootMessages));

        List<MessageNodeResource> mnrM1Replies = mnrTree.get(0).getChildren();
        assertTrue(mnrListContainsMessages(mnrM1Replies, m1Replies));
    }

    //MBS.CTFMB.8
    @Test
    public void createMessageNodeTreeCountIs3And1RootsAnd2LeafAndHasRepliesBeforeRoot()
    {
        MessageBoard messageBoard = new MessageBoard();
        List<Message> allMessages = new ArrayList<>();
        List<Message> rootMessages = new ArrayList<>();
        List<Message> m1Replies = new ArrayList<>();

        Message m1 = MessageGenerator.createMockMessage("m1Ownerr", 1l, null);
        rootMessages.add(m1);

        Message m2 = MessageGenerator.createMockMessage("m2Ownerr", 2l, m1);
        m1Replies.add(m2);

        Message m3 = MessageGenerator.createMockMessage("m3Ownerr", 3l, m1);
        m1Replies.add(m3);

        allMessages.add(m2);
        allMessages.add(m3);
        allMessages.add(m1);

        messageBoard.setAllMessages(allMessages);
        List<MessageNodeResource> mnrTree = messageBoard.createMessageNodeTree();

        //need to make sure contents of tree are correct
        assertEquals(1, mnrTree.size());
        assertTrue(mnrListContainsMessages(mnrTree, rootMessages));

        List<MessageNodeResource> mnrM1Replies = mnrTree.get(0).getChildren();
        assertTrue(mnrListContainsMessages(mnrM1Replies, m1Replies));
    }

    private void getRepliesToMessageBase(int replyCount)
    {
        MessageBoard messageBoard = new MessageBoard();
        messageBoard.setAllMessages(new LinkedList<>());

        //add root messages
        int i = 0;
        for(i = i; i < 2; i++)
        {
            Message message = MessageGenerator.createMessage("owner" + i, i, null, messageBoard);
            messageBoard.getAllMessages().add(message);
        }

        //add replies
        Message replyTo = messageBoard.getAllMessages().get(0);
        List<Message> eReplies = new LinkedList<>();
        for(int j = 0; j < replyCount; j++)
        {
            int id = j + i;
            Message reply = MessageGenerator.createMessage("owner" + id, id, replyTo, messageBoard);
            eReplies.add(reply);
            messageBoard.getAllMessages().add(reply);
        }

        //test getRepliesToMessage
        List<Message> aReplies = messageBoard.findRepliesToMessage(replyTo);
        assertEquals(eReplies.size(), aReplies.size());
        for(Message aReply : aReplies)
        {
            boolean hasMatch = false;
            for(Message eReply: eReplies)
            {
                if(aReply.equals(eReply))
                {
                    hasMatch = true;
                    break;
                }
            }
            assertTrue(hasMatch);
        }
    }

    //MB.GRTM.1
    @Test
    public void getRepliesToMessageWithZeroReplies()
    {
        getRepliesToMessageBase(0);
    }

    //MB.GRTM.2
    @Test
    public void getRepliesToMessageWithOneReply()
    {
        getRepliesToMessageBase(1);
    }

    //MB.GRTM.3
    @Test
    public void getRepliesToMessageWithMoreThanOneReply()
    {
        getRepliesToMessageBase(2);
    }
}
