package com.desmond.mapeventsapp.security.acl.service.event;

import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.persistence.entity.*;
import org.junit.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class EventServiceAclTestSaveGroupEventPicture extends EventServiceAclTest
{
    private void saveEventPictureBase(GroupUser.MembershipLevels membershipLevel) throws Exception
    {
        User user = createUserAndSave(USERNAME);
        //it does not matter that user is the owner of the group because permissions not based on eventOwner var
        Group groupEventOwner = GroupGenerator.generateValidGroup(user, "testGroup123", "description", Group.PrivacyPolicies.PRIVATE);
        groupRepository.save(groupEventOwner);
        groupService.changeMembershipLevel(membershipLevel, groupEventOwner, user);
        //permission on the event does not matter in this context
        Event event = createEventAndSave(groupEventOwner, Event.EventAuthorization.PUBLIC, null, user.getUsername());
        MockMultipartFile fileM = new MockMultipartFile("file", "fileName", "text/plain", "some xml".getBytes());
        eventService.saveGroupEventPicture(event, fileM);
    }

    //ESA.SGEP.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void saveEventPictureAsNonMember() throws Exception
    {
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.NONE;
        saveEventPictureBase(membershipLevel);
    }

    //ESA.SGEP.2
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void saveEventPictureAsMember() throws Exception
    {
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.MEMBER;
        saveEventPictureBase(membershipLevel);
    }

    //ESA.SGEP.3
    @Test()
    @WithMockUser(USERNAME)
    public void saveEventPictureeAsAdmin() throws Exception
    {
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.ADMIN;
        saveEventPictureBase(membershipLevel);
    }

    //ESA.SGEP.4
    @Test()
    @WithMockUser(USERNAME)
    public void saveEventPictureeAsOwner() throws Exception
    {
        GroupUser.MembershipLevels membershipLevel = GroupUser.MembershipLevels.OWNER;
        saveEventPictureBase(membershipLevel);
    }
}
