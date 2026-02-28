package com.desmond.mapeventsapp.security.acl.service.messageboard;

import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.junit.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class MessageBoardAclTestCreateTree extends MessageBoardAclTest
{
    private void createTreeForMessageBoardBase(boolean hasTargetAuth, boolean hasParentAuth, boolean mbIsPrivate)
    {
        MessageBoard messageBoard = createMessageBoardWithPermissionsAndSave(USERNAME, hasTargetAuth, hasParentAuth, mbIsPrivate);
        messageBoardService.createTreeForMessageBoard(messageBoard);
    }

    //MBSA.CTFMB.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void createTreeForMessageBoard()
    {
        boolean hasTargetAuth = false;
        boolean hasParentAuth = false;
        boolean mbIsPrivate = true;
        createTreeForMessageBoardBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CTFMB.2
    @Test()
    @WithMockUser(USERNAME)
    public void createTreeForMessageBoardMbIsPublic()
    {
        boolean hasTargetAuth = false;
        boolean hasParentAuth = false;
        boolean mbIsPrivate = false;
        createTreeForMessageBoardBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CTFMB.3
    @Test()
    @WithMockUser(USERNAME)
    public void createTreeForMessageBoardAuthOnParent()
    {
        boolean hasTargetAuth = false;
        boolean hasParentAuth = true;
        boolean mbIsPrivate = true;
        createTreeForMessageBoardBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CTFMB.4
    @Test()
    @WithMockUser(USERNAME)
    public void createTreeForMessageBoardAuthOnTarget()
    {
        boolean hasTargetAuth = true;
        boolean hasParentAuth = false;
        boolean mbIsPrivate = true;
        createTreeForMessageBoardBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }

    //MBSA.CTFMB.5
    @Test()
    @WithMockUser(USERNAME)
    public void createTreeForMessageBoardAuthOnTargetAndAuthOnParent()
    {
        boolean hasTargetAuth = true;
        boolean hasParentAuth = true;
        boolean mbIsPrivate = true;
        createTreeForMessageBoardBase(hasTargetAuth, hasParentAuth, mbIsPrivate);
    }
}
