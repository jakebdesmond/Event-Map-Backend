package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GroupControllerTestMessageBoard extends GroupControllerTestBase
{
    private static String USERNAME = "testUser123";

    private void messageBoardBase(String uri, boolean userIsAuthorized, long groupId, boolean hasMatchingGroup, boolean messageBoardNotNull, int status, boolean messageBoardReturned) throws Exception
    {
        Group group = Mockito.mock(Group.class);
        MessageBoard mb = new MessageBoard();
        long messageBoardId = 5l;
        mb.setId(messageBoardId);
        mockFindById(group, groupId, hasMatchingGroup);
        if(userIsAuthorized)
        {
            if(messageBoardNotNull)
            {
                Mockito.when(groupService.findGroupMessageBoardWithAcl(group)).thenReturn(mb);
            }
        }
        else
        {
            Mockito.when(groupService.findGroupMessageBoardWithAcl(group)).thenThrow(AccessDeniedException.class);
        }
        ResultMatcher jsonMatcher = messageBoardReturned ? jsonPath("$.id").value(messageBoardId) : jsonPath("$.id").doesNotExist();
        mockMvc.perform(get(uri))
                .andExpect(status().is(status))
                .andExpect(jsonMatcher);
    }

    //GC.MB.1
    @Test
    @WithAnonymousUser
    public void messageBoard() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/messageBoard", groupId);
        boolean hasMatchingGroup = true;
        boolean userIsAuthorized = true;
        boolean messageBoardNotNull = true;
        int status = 200;
        boolean messageBoardReturned = true;
        messageBoardBase(uri, userIsAuthorized, groupId, hasMatchingGroup, messageBoardNotNull, status, messageBoardReturned);
    }

    //GC.MB.2
    @Test
    @WithAnonymousUser
    public void messageBoardNullMb() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/messageBoard", groupId);
        boolean hasMatchingGroup = true;
        boolean userIsAuthorized = true;
        boolean messageBoardNotNull = false;
        int status = 200;
        boolean messageBoardReturned = false;
        messageBoardBase(uri, userIsAuthorized, groupId, hasMatchingGroup, messageBoardNotNull, status, messageBoardReturned);
    }

    //GC.MB.3
    @Test
    @WithAnonymousUser
    public void messageBoardGroupIdDoesNotMatch() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/messageBoard", groupId);
        boolean hasMatchingGroup = false;
        boolean userIsAuthorized = true;
        boolean messageBoardNotNull = true;
        int status = 404;
        boolean messageBoardReturned = false;
        messageBoardBase(uri, userIsAuthorized, groupId, hasMatchingGroup, messageBoardNotNull, status, messageBoardReturned);
    }

    //GC.MB.4
    @Test
    @WithAnonymousUser
    public void messageBoardGroupIdIsNull() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/null/messageBoard");
        boolean hasMatchingGroup = true;
        boolean userIsAuthorized = true;
        boolean messageBoardNotNull = true;
        int status = 400;
        boolean messageBoardReturned = false;
        messageBoardBase(uri, userIsAuthorized, groupId, hasMatchingGroup, messageBoardNotNull, status, messageBoardReturned);
    }

    //GC.MB.5
    @Test
    @WithAnonymousUser
    public void messageBoardUserIsNotAuthorized() throws Exception
    {
        long groupId = 1l;
        String uri = String.format("/groups/%d/messageBoard", groupId);
        boolean hasMatchingGroup = true;
        boolean userIsAuthorized = false;
        boolean messageBoardNotNull = true;
        int status = 403;
        boolean messageBoardReturned = false;
        messageBoardBase(uri, userIsAuthorized, groupId, hasMatchingGroup, messageBoardNotNull, status, messageBoardReturned);
    }
}
