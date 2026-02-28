package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import java.net.URI;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


public class GroupControllerTestUploadProfilePicture extends GroupControllerTestBase
{
    private static String USERNAME = "testUser123";
    private void uploadProfilePictureBase(String uri, boolean userHasAuthorization, boolean userIsAuthenticated, boolean groupExists, boolean fileNotEmpty, boolean fileNotNull, int eStatus) throws Exception
    {
        String fileName = "testFile123";
        MockMultipartFile file = new MockMultipartFile("file", fileName, "text/plain", fileNotEmpty ? "some xml".getBytes() : new byte[0]);
        Group group = new Group(GroupGenerator.createGroupDto(), Mockito.mock(User.class));
        group.setId(0l);
        if(groupExists)
        {
            Mockito.when(groupService.findById(anyLong())).thenReturn(group);
        }
        else
        {
            Mockito.when(groupService.findById(anyLong())).thenThrow(EntityNotFoundException.class);
        }
        if(userHasAuthorization)
        {
            Mockito.when(groupService.saveProfilePictureWithAcl(any(Group.class), any(MultipartFile.class))).thenAnswer(inv -> {
                group.setProfilePictureUri(new URI(fileName));
                return group;
            });
        }
        else
        {
            Mockito.when(groupService.saveProfilePictureWithAcl(any(Group.class), any(MultipartFile.class))).thenThrow(AccessDeniedException.class);
        }
        GroupResource groupResource = new GroupResource(group, null);
        groupResource.addLinks();
        Mockito.when(groupService.createGroupResourceWithAcl(eq(group), any())).thenReturn(groupResource);
        Consumer<ResultActions> handleMockResponse = eStatus == 200 ? ra -> {
            try {
                ra.andExpect(jsonPath("$.group.profilePictureUri").value(fileName));
            } catch (Exception e) {e.printStackTrace();}
        } : ra -> {
            try {
                ra.andExpect(jsonPath("$.group.profilePictureUri").doesNotExist());
            } catch (Exception e) {e.printStackTrace();}
        };

        if(fileNotNull)
        {
            handleMockResponse.accept(mockMvc.perform(multipart(uri)
                    .file(file)
                    .headers(MockMVCHelper.buildHeaders(MockMVCHelper.nonExpiredJwt(userIsAuthenticated ? USERNAME : null))))
                    .andExpect(status().is(eStatus)));
        }
        else
        {
            handleMockResponse.accept(mockMvc.perform(multipart(uri)
                    .headers(MockMVCHelper.buildHeaders(MockMVCHelper.nonExpiredJwt(userIsAuthenticated ? USERNAME : null))))
                    .andExpect(status().is(eStatus)));
        }
    }

    //GC.UPP.1
    @Test
    public void uploadProfilePicture() throws Exception
    {
        String uri = "/groups/1/profile_picture";
        boolean userHasAuthorization = true;
        boolean userIsAuthenticated = true;
        boolean groupExists = true;
        boolean fileNotEmpty = true;
        boolean fileNotNull = true;
        int eStatus = 200;
        uploadProfilePictureBase(uri, userHasAuthorization, userIsAuthenticated, groupExists, fileNotEmpty, fileNotNull, eStatus);
    }

    //GC.UPP.2
    @Test
    public void uploadProfilePictureGroupDoesNotExist() throws Exception
    {
        String uri = "/groups/1/profile_picture";
        boolean userHasAuthorization = true;
        boolean userIsAuthenticated = true;
        boolean groupExists = false;
        boolean fileNotEmpty = true;
        boolean fileNotNull = true;
        int eStatus = 404;
        uploadProfilePictureBase(uri, userHasAuthorization, userIsAuthenticated, groupExists, fileNotEmpty, fileNotNull, eStatus);
    }

    //GC.UPP.3
    @Test
    public void uploadProfilePictureGroupIdIsNull() throws Exception
    {
        String uri = "/groups/null/profile_picture";
        boolean userHasAuthorization = true;
        boolean userIsAuthenticated = true;
        boolean groupExists = true;
        boolean fileNotEmpty = true;
        boolean fileNotNull = true;
        int eStatus = 400;
        uploadProfilePictureBase(uri, userHasAuthorization, userIsAuthenticated, groupExists, fileNotEmpty, fileNotNull, eStatus);
    }

    //GC.UPP.4
    @Test
    public void uploadProfilePictureFileIsEmpty() throws Exception
    {
        String uri = "/groups/1/profile_picture";
        boolean userHasAuthorization = true;
        boolean userIsAuthenticated = true;
        boolean groupExists = true;
        boolean fileNotEmpty = false;
        boolean fileNotNull = true;
        int eStatus = 200;
        uploadProfilePictureBase(uri, userHasAuthorization, userIsAuthenticated, groupExists, fileNotEmpty, fileNotNull, eStatus);
    }

    //GC.UPP.5
    @Test
    public void uploadProfilePictureFileIsNull() throws Exception
    {
        String uri = "/groups/1/profile_picture";
        boolean userHasAuthorization = true;
        boolean userIsAuthenticated = true;
        boolean groupExists = true;
        boolean fileNotEmpty = true;
        boolean fileNotNull = false;
        int eStatus = 400;
        uploadProfilePictureBase(uri, userHasAuthorization, userIsAuthenticated, groupExists, fileNotEmpty, fileNotNull, eStatus);
    }

    //GC.UPP.6
    @Test
    public void uploadProfilePictureUserHasNoAuthorization() throws Exception
    {
        String uri = "/groups/1/profile_picture";
        boolean userHasAuthorization = false;
        boolean userIsAuthenticated = true;
        boolean groupExists = true;
        boolean fileNotEmpty = true;
        boolean fileNotNull = true;
        int eStatus = 403;
        uploadProfilePictureBase(uri, userHasAuthorization, userIsAuthenticated, groupExists, fileNotEmpty, fileNotNull, eStatus);
    }

    //GC.UPP.7
    @Test
    public void uploadProfilePictureUserNotAuthenticated() throws Exception
    {
        String uri = "/groups/1/profile_picture";
        boolean userHasAuthorization = true;
        boolean userIsAuthenticated = false;
        boolean groupExists = true;
        boolean fileNotEmpty = true;
        boolean fileNotNull = true;
        int eStatus = 401;
        uploadProfilePictureBase(uri, userHasAuthorization, userIsAuthenticated, groupExists, fileNotEmpty, fileNotNull, eStatus);
    }
}
