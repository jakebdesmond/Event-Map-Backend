package com.desmond.mapeventsapp.security.acl.service.event;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.EventOwner;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class EventServiceAclTestSaveUserEventPicture extends EventServiceAclTest
{
    private void saveUserEventPictureBase(boolean userIsOwner) throws Exception
    {
        User user = createUserAndSave(USERNAME);
        EventOwner eventOwner = userIsOwner ? user : createUserAndSave("eventOwner");
        //permission on event doesn't matter here because we do not evaluate that when saving profile picture
        Event event = createEventAndSave(eventOwner, Event.EventAuthorization.PUBLIC, null, user.getUsername());
        MockMultipartFile fileM = new MockMultipartFile("file", "fileName", "text/plain", "some xml".getBytes());
        eventService.saveUserEventPicture(event, fileM);
    }

    //ESA.SUEP.1
    @Test()
    @WithMockUser(USERNAME)
    public void saveUserEventPicture() throws Exception
    {
        Boolean userIsOwner = true;
        saveUserEventPictureBase(userIsOwner);
    }

    //ESA.SUEP.2
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void saveUserEventPictureUserHasReadOnParent() throws Exception
    {
        Boolean userIsOwner = false;
        saveUserEventPictureBase(userIsOwner);
    }
}
