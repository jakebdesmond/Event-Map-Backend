package com.desmond.mapeventsapp.security.acl.service.messageboard;

import com.desmond.mapeventsapp.helpers.MessageGenerator;
import com.desmond.mapeventsapp.persistence.dto.MessageDto;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class MessageBoardAclTestCreateMessage extends MessageBoardAclTest
{
    private void createMessageBase(boolean hasTargetAuth, boolean hasParentAuth, boolean mbIsPrivate)
    {
        User messageOwner = createUserAndSave(USERNAME1);
        MessageBoard messageBoard = createMessageBoardWithPermissionsAndSave(USERNAME, hasTargetAuth, hasParentAuth, mbIsPrivate);
        MessageDto dto = MessageGenerator.generateMessageDto();
        messageBoardService.createMessage(dto, messageBoard, messageOwner);
    }

    //MBSA.CM.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void createMessage()
    {
        boolean hasTargetAuth = false;
        boolean hasParentAuth = false;
        boolean mbIsPrivate = true;
        createMessageBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CM.2
    @Test()
    @WithMockUser(USERNAME)
    public void createMessageMbIsPublic()
    {
        boolean hasTargetAuth = false;
        boolean hasParentAuth = false;
        boolean mbIsPrivate = false;
        createMessageBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CM.3
    @Test()
    @WithMockUser(USERNAME)
    public void createMessageAuthOnParent()
    {
        boolean hasTargetAuth = false;
        boolean hasParentAuth = true;
        boolean mbIsPrivate = true;
        createMessageBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CM.4
    @Test()
    @WithMockUser(USERNAME)
    public void createMessageAuthOnTarget()
    {
        boolean hasTargetAuth = true;
        boolean hasParentAuth = false;
        boolean mbIsPrivate = true;
        createMessageBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CM.5
    @Test()
    @WithMockUser(USERNAME)
    public void createMessageAuthOnTargetAndAuthOnParent()
    {
        boolean hasTargetAuth = true;
        boolean hasParentAuth = true;
        boolean mbIsPrivate = true;
        createMessageBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }
}
