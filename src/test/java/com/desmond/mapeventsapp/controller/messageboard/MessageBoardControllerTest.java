package com.desmond.mapeventsapp.controller.messageboard;

import com.desmond.mapeventsapp.controller.ControllerTestBase;
import com.desmond.mapeventsapp.controller.MessageBoardController;
import com.desmond.mapeventsapp.controller.helpers.UserMockHelper;
import com.desmond.mapeventsapp.hateoas.MessageNodeResource;
import com.desmond.mapeventsapp.helpers.MessageGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.dto.MessageDto;
import com.desmond.mapeventsapp.persistence.entity.Message;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.MessageBoardService;
import com.desmond.mapeventsapp.service.UserService;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MessageBoardController.class)
public class MessageBoardControllerTest extends ControllerTestBase
{
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MessageBoardService messageBoardService;

    @MockBean
    private UserService userService;

    private void messageTreeBase(String uri, String username, boolean sessionUserHasAuth, long mbId, boolean mbExists, boolean childrenExist, int mbMessageCount, int eStatus) throws Exception
    {
        long userId = 3l;
        UserMockHelper.createSessionUserAndMock(userService, username, userId);
        MessageBoard messageBoard = Mockito.mock(MessageBoard.class);
        Mockito.when(messageBoard.getId()).thenReturn(mbId);
        if(mbExists)
        {
            Mockito.when(messageBoardService.findById(mbId)).thenReturn(messageBoard);
        }
        else
        {
            Mockito.when(messageBoardService.findById(mbId)).thenThrow(EntityNotFoundException.class);
        }
        List<MessageNodeResource> messageNodeResourceList = new ArrayList<>();
        if(mbMessageCount > 0)
        {
            String ownerUsername = "testUser123";
            MessageNodeResource mnr = MessageGenerator.createMessageNodeResource(ownerUsername, 0, null, new ArrayList<>());
            messageNodeResourceList.add(mnr);
            if(mbMessageCount > 1)
            {
                MessageNodeResource mnr2 = MessageGenerator.createMessageNodeResource(ownerUsername, 1, null, new ArrayList<>());
                if(childrenExist)
                {
                    mnr2.setParent(mnr);
                    mnr.getChildren().add(mnr2);
                }
                else
                {
                    messageNodeResourceList.add(mnr2);
                }
            }
        }
        if(sessionUserHasAuth)
        {
            Mockito.when(messageBoardService.createTreeForMessageBoard(messageBoard)).thenReturn(messageNodeResourceList);
        }
        else
        {
            Mockito.when(messageBoardService.createTreeForMessageBoard(messageBoard)).thenThrow(AccessDeniedException.class);
        }
        ResultActions resultActions = mockMvc.perform(get(uri));
        resultActions.andExpect(status().is(eStatus));
        if(eStatus == 200)
        {
            int rootCount = mbMessageCount == 2 && childrenExist ? 1 : mbMessageCount;
            if(mbMessageCount > 0)
            {
                resultActions.andExpect(jsonPath("$._embedded.messageNodeResourceList", hasSize(rootCount)));
                resultActions.andExpect(jsonPath("$._embedded.messageNodeResourceList[0].messageResource.message.id").value(0));
                if(mbMessageCount == 2)
                {
                    if(!childrenExist)
                    {
                        resultActions.andExpect(jsonPath("$._embedded.messageNodeResourceList[1].messageResource.message.id").value(1));
                    }
                    else
                    {
                        resultActions.andExpect(jsonPath("$._embedded.messageNodeResourceList[0].children[0].messageResource.message.id").value(1));
                    }
                }
            }
            else
            {
                resultActions.andExpect(jsonPath("$._embedded.messageNodeResourceList").doesNotExist());
            }
        }
    }

    //MBC.MT.1
    @Test
    public void messageTree() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = true;
        boolean mbExists = true;
        boolean childrenExist = false;
        int mbMessageCount = 0;
        int eStatus = 200;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.2
    @Test
    public void messageTreeMessageCountIs1() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = true;
        boolean mbExists = true;
        boolean childrenExist = false;
        int mbMessageCount = 1;
        int eStatus = 200;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.3
    @Test
    public void messageTreeMessageCountIs2() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = true;
        boolean mbExists = true;
        boolean childrenExist = false;
        int mbMessageCount = 2;
        int eStatus = 200;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.4
    @Test
    public void messageTreeMessageCountIs2AndHasChildren() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = true;
        boolean mbExists = true;
        boolean childrenExist = true;
        int mbMessageCount = 2;
        int eStatus = 200;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.5
    @Test
    public void messageTreeMessageBoardDoesNotExist() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = true;
        boolean mbExists = false;
        boolean childrenExist = false;
        int mbMessageCount = 0;
        int eStatus = 404;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.6
    @Test
    public void messageTreeMessageBoardIdIsNull() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/null/messages");
        boolean sessionUserHasAuth = true;
        boolean mbExists = true;
        boolean childrenExist = false;
        int mbMessageCount = 0;
        int eStatus = 400;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.7
    @Test
    public void messageTreeSessionUserIsNotAuthorized() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = false;
        boolean mbExists = true;
        boolean childrenExist = false;
        int mbMessageCount = 0;
        int eStatus = 403;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.8
    @Test
    public void messageTreeJwtIsNull() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = true;
        boolean mbExists = true;
        boolean childrenExist = false;
        int mbMessageCount = 0;
        int eStatus = 200;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    //MBC.MT.9
    @Test
    public void messageTreeJwtIsNullAndMessageCountIs1() throws Exception
    {
        String username = "username";
        long mbId = 2l;
        String uri = String.format("/messageBoards/%d/messages", mbId);
        boolean sessionUserHasAuth = true;
        boolean mbExists = true;
        boolean childrenExist = false;
        int mbMessageCount = 1;
        int eStatus = 200;
        messageTreeBase(uri, username, sessionUserHasAuth, mbId, mbExists, childrenExist, mbMessageCount, eStatus);
    }

    private void createMessageBase(String uri, String username, boolean sessionUserHasAuth, long messageBoardId, boolean messageBoardExists, boolean dtoIsValid, boolean dtoIsNotEmpty, int eStatus) throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        long userId = 3l;
        User sessionUser = UserMockHelper.createSessionUserAndMock(userService, username, userId);
        MessageBoard messageBoard = Mockito.mock(MessageBoard.class);
        Mockito.when(messageBoard.getId()).thenReturn(messageBoardId);
        if(messageBoardExists)
        {
            Mockito.when(messageBoardService.findById(messageBoardId)).thenReturn(messageBoard);
        }
        else
        {
            Mockito.when(messageBoardService.findById(messageBoardId)).thenThrow(EntityNotFoundException.class);
        }
        String messageText = dtoIsValid ? "message text" : "";
        MessageDto dto = new MessageDto(messageText, false, 0l);
        String json = dtoIsNotEmpty ? MockMVCHelper.asJsonString(dto) : "";
        Message message = new Message(dto, new Date(), messageBoard, sessionUser, null);
        if(sessionUserHasAuth)
        {
            Mockito.when(messageBoardService.createMessage(any(), any(), any())).thenReturn(message);
        }
        else
        {
            Mockito.when(messageBoardService.createMessage(any(), any(), any())).thenThrow(AccessDeniedException.class);
        }
        ResultActions ra = mockMvc.perform(post(uri)
                .headers(MockMVCHelper.buildHeaders(jwt))
                .characterEncoding("utf-8")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON_VALUE));
        ra.andExpect(status().is(eStatus));
        if(eStatus == 200)
        {
            ra.andExpect(jsonPath("$.message.text").value(messageText));
        }
    }

    //MBC.CM.1
    @Test
    @WithMockUser
    public void createMessage() throws Exception
    {
        String sessionUsername = "testUser123";
        long messageBoardId = 6l;
        String uri = String.format("/messageBoards/%d/messages", messageBoardId);
        boolean sessionUserHasAuth = true;
        boolean messageBoardExists = true;
        boolean dtoIsValid = true;
        boolean dtoIsNotEmpty = true;
        int eStatus = 200;
        createMessageBase(uri, sessionUsername, sessionUserHasAuth, messageBoardId, messageBoardExists, dtoIsValid, dtoIsNotEmpty, eStatus);
    }

    //MBC.CM.2
    @Test
    public void createMessageDtoIsInvalid() throws Exception
    {
        String sessionUsername = "testUser123";
        long messageBoardId = 6l;
        String uri = String.format("/messageBoards/%d/messages", messageBoardId);
        boolean sessionUserHasAuth = true;
        boolean messageBoardExists = true;
        boolean dtoIsValid = false;
        boolean dtoIsNotEmpty = true;
        int eStatus = 400;
        createMessageBase(uri, sessionUsername, sessionUserHasAuth, messageBoardId, messageBoardExists, dtoIsValid, dtoIsNotEmpty, eStatus);
    }

    //MBC.CM.3
    @Test
    public void createMessageDtoIsEmpty() throws Exception
    {
        String sessionUsername = "testUser123";
        long messageBoardId = 6l;
        String uri = String.format("/messageBoards/%d/messages", messageBoardId);
        boolean sessionUserHasAuth = true;
        boolean messageBoardExists = true;
        boolean dtoIsValid = false;
        boolean dtoIsNotEmpty = false;
        int eStatus = 400;
        createMessageBase(uri, sessionUsername, sessionUserHasAuth, messageBoardId, messageBoardExists, dtoIsValid, dtoIsNotEmpty, eStatus);
    }

    //MBC.CM.4
    @Test
    public void createMessageMessageBoardDoesNotExist() throws Exception
    {
        String sessionUsername = "testUser123";
        long messageBoardId = 6l;
        String uri = String.format("/messageBoards/%d/messages", messageBoardId);
        boolean sessionUserHasAuth = true;
        boolean messageBoardExists = false;
        boolean dtoIsValid = true;
        boolean dtoIsNotEmpty = true;
        int eStatus = 404;
        createMessageBase(uri, sessionUsername, sessionUserHasAuth, messageBoardId, messageBoardExists, dtoIsValid, dtoIsNotEmpty, eStatus);
    }

    //MBC.CM.5
    @Test
    public void createMessageMessageBoardIdIsNull() throws Exception
    {
        String sessionUsername = "testUser123";
        long messageBoardId = 6l;
        String uri = String.format("/messageBoards/null/messages");
        boolean sessionUserHasAuth = true;
        boolean messageBoardExists = true;
        boolean dtoIsValid = true;
        boolean dtoIsNotEmpty = true;
        int eStatus = 400;
        createMessageBase(uri, sessionUsername, sessionUserHasAuth, messageBoardId, messageBoardExists, dtoIsValid, dtoIsNotEmpty, eStatus);
    }

    //MBC.CM.6
    @Test
    public void createMessageSessionUserDoesNotHaveAuthorization() throws Exception
    {
        String sessionUsername = "testUser123";
        long messageBoardId = 6l;
        String uri = String.format("/messageBoards/%d/messages", messageBoardId);
        boolean sessionUserHasAuth = false;
        boolean messageBoardExists = true;
        boolean dtoIsValid = true;
        boolean dtoIsNotEmpty = true;
        int eStatus = 403;
        createMessageBase(uri, sessionUsername, sessionUserHasAuth, messageBoardId, messageBoardExists, dtoIsValid, dtoIsNotEmpty, eStatus);
    }
}
