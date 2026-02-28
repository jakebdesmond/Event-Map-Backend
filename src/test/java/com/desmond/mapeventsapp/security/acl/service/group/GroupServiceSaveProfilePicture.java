package com.desmond.mapeventsapp.security.acl.service.group;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;

import static org.mockito.ArgumentMatchers.any;

//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class GroupServiceSaveProfilePicture extends GroupServiceAclTest
{
    private static final String USERNAME = "testUser123";

    private void saveProfilePictureBase(Permission permission) throws Exception
    {
        User user = createUserAndSave(USERNAME);
        Group group = createGroupAndSave(null);
        if(permission != null)
        {
            permissionService.addPermissionForUser(group, permission, user.getUsername());
        }
        //Mockito.when(fileStoreM.storeFile(any(), any(), any(), any(), any())).thenReturn(new URI("filename"));
        MockMultipartFile fileM = new MockMultipartFile("file", "fileName", "text/plain", "some xml".getBytes());
        groupService.saveProfilePictureWithAcl(group, fileM);
    }

    //GSA.SPP.1
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void saveProfilePicture() throws Exception
    {
        Permission permission = null;
        saveProfilePictureBase(permission);
    }

    //GSA.SPP.2
    @Test(expected = AccessDeniedException.class)
    @WithMockUser(USERNAME)
    public void saveProfilePictureUserHasRead() throws Exception
    {
        Permission permission = BasePermission.READ;
        saveProfilePictureBase(permission);
    }

    //GSA.SPP.3
    @Test()
    @WithMockUser(USERNAME)
    public void saveProfilePictureUserHasWrite() throws Exception
    {
        Permission permission = BasePermission.WRITE;
        saveProfilePictureBase(permission);
    }

    //GSA.SPP.4
    @Test()
    @WithMockUser(USERNAME)
    public void saveProfilePictureUserHasAdmin() throws Exception
    {
        Permission permission = BasePermission.ADMINISTRATION;
        saveProfilePictureBase(permission);
    }

    //GSA.SPP.5
    @Test(expected = AccessDeniedException.class)
    @WithAnonymousUser
    public void saveProfilePictureUserIsAnonymous() throws Exception
    {
        Permission permission = null;
        saveProfilePictureBase(permission);
    }
}
