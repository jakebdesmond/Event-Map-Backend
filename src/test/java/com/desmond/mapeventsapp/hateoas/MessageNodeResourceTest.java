package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.persistence.entity.Message;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.junit.Assert.assertTrue;

public class MessageNodeResourceTest
{
    private MessageNodeResource createTestMessageNodeResource(Date messageDate, String ownerName)
    {
        User user = new User();
        user.setUsername(ownerName);
        Message message = new Message();
        message.setMessageOwner(user);
        message.setDate(messageDate);
        MessageResource messageResource = new MessageResource(message);
        MessageNodeResource messageNodeResource = new MessageNodeResource(messageResource, null, new ArrayList<>());
        return messageNodeResource;
    }

    private boolean isSortedByDate(List<MessageNodeResource> messageNodeResourceList)
    {
        Date previous = null;
        for(MessageNodeResource mnr : messageNodeResourceList)
        {
            if(previous != null)
            {
                if(mnr.getMessageResource().getMessage().getDate().before(previous))
                {
                    return false;
                }
            }
            previous = mnr.getMessageResource().getMessage().getDate();
            boolean childrenSorted = mnr.getChildren().size() > 0 ? isSortedByDate(mnr.getChildren()) : true;
            if(!childrenSorted)
            {
                return false;
            }
        }
        return true;
    }

    //MBS.RSBD.1
    @Test
    public void sortListByDateRecursively()
    {
        List<MessageNodeResource> messageNodeResourceList = new ArrayList<>();
        MessageNodeResource.sortListByDateRecursively(messageNodeResourceList);
        assertEquals(0, messageNodeResourceList.size());
    }

    //MBS.RSBD.2
    @Test
    public void sortListByDateRecursivelyCountIs1()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);
        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertEquals(1, rootMnrList.size());
    }

    //MBS.RSBD.3
    @Test
    public void sortListByDateRecursivelyCountIs2AndRootIs2()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() - 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);
        rootMnrList.add(mnr2);

        assertFalse(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }

    //MBS.RSBD.4
    @Test
    public void sortListByDateRecursivelyCountIs2AndRootIs1AndLeavesIs1()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() + 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        mnr2.setParent(mnr1);
        mnr1.getChildren().add(mnr2);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);

        assertTrue(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }

    //MBS.RSBD.5
    @Test
    public void sortListByDateRecursivelyCountIs3AndRootIs3()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() + 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        Date date3 = new Date(date1.getTime() + 2000);
        String ownerName3 = "testUser3";
        MessageNodeResource mnr3 = createTestMessageNodeResource(date3, ownerName3);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);
        rootMnrList.add(mnr2);
        rootMnrList.add(mnr3);

        assertTrue(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }

    //MBS.RSBD.6
    @Test
    public void sortListByDateRecursivelyCountIs3AndRootIs3Unsorted()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() - 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        Date date3 = new Date(date1.getTime() - 2000);
        String ownerName3 = "testUser3";
        MessageNodeResource mnr3 = createTestMessageNodeResource(date3, ownerName3);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);
        rootMnrList.add(mnr2);
        rootMnrList.add(mnr3);

        assertFalse(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }

    //MBS.RSBD.7
    @Test
    public void sortListByDateRecursivelyCountIs3AndRootIs2LeavesIs1()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() + 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        Date date3 = new Date(date1.getTime() + 2000);
        String ownerName3 = "testUser3";
        MessageNodeResource mnr3 = createTestMessageNodeResource(date3, ownerName3);

        mnr3.setParent(mnr1);
        mnr1.getChildren().add(mnr3);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);
        rootMnrList.add(mnr2);

        assertTrue(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }

    //MBS.RSBD.8
    @Test
    public void sortListByDateRecursivelyCountIs3AndRootIs2LeavesIs1Unsorted()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() - 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        Date date3 = new Date(date1.getTime() - 2000);
        String ownerName3 = "testUser3";
        MessageNodeResource mnr3 = createTestMessageNodeResource(date3, ownerName3);

        mnr3.setParent(mnr1);
        mnr1.getChildren().add(mnr3);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);
        rootMnrList.add(mnr2);

        assertFalse(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }

    //MBS.RSBD.9
    @Test
    public void sortListByDateRecursivelyCountIs3AndRootIs1LeavesIs2()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() + 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        Date date3 = new Date(date1.getTime() + 2000);
        String ownerName3 = "testUser3";
        MessageNodeResource mnr3 = createTestMessageNodeResource(date3, ownerName3);

        mnr2.setParent(mnr1);
        mnr1.getChildren().add(mnr2);

        mnr3.setParent(mnr1);
        mnr1.getChildren().add(mnr3);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);

        assertTrue(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }

    //MBS.RSBD.10
    @Test
    public void sortListByDateRecursivelyCountIs3AndRootIs1LeavesIs2Unsorted()
    {
        Date date1 = new Date();
        String ownerName1 = "testUser1";
        MessageNodeResource mnr1 = createTestMessageNodeResource(date1, ownerName1);

        Date date2 = new Date(date1.getTime() - 1000);
        String ownerName2 = "testUser2";
        MessageNodeResource mnr2 = createTestMessageNodeResource(date2, ownerName2);

        Date date3 = new Date(date1.getTime() - 2000);
        String ownerName3 = "testUser3";
        MessageNodeResource mnr3 = createTestMessageNodeResource(date3, ownerName3);

        mnr2.setParent(mnr1);
        mnr1.getChildren().add(mnr2);

        mnr3.setParent(mnr1);
        mnr1.getChildren().add(mnr3);

        List<MessageNodeResource> rootMnrList = new ArrayList<>();
        rootMnrList.add(mnr1);

        assertFalse(isSortedByDate(rootMnrList));
        MessageNodeResource.sortListByDateRecursively(rootMnrList);
        assertTrue(isSortedByDate(rootMnrList));
    }
}
