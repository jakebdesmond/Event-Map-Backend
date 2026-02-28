package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupUser;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.entity.embedded.GroupUserKey;
import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.service.exception.FileEmptyException;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class GroupServiceTestSaveProfilePicture extends GroupServiceTestBase
{
    private void saveProfilePictureBase(boolean picturePathIsNull, boolean pictureIsEmpty, boolean userHasAuth) throws FileStorageException, URISyntaxException, IOException
    {
        String fileName = "picture";
        MockMultipartFile picture = new MockMultipartFile("file", fileName, "text/plain", pictureIsEmpty ? new byte[0] : "some xml".getBytes());
        Group eGroup = new Group();
        eGroup.setId(5l);
        eGroup.setMembers(new ArrayList<>());
        User user = new User();
        user.setUsername("testUser123");
        if(userHasAuth)
        {
            eGroup.addMember(new GroupUser(new GroupUserKey(eGroup, user), GroupUser.MembershipLevels.MEMBER));
        }
        if(!picturePathIsNull)
        {
            eGroup.setProfilePictureUri(new URI("notNull"));
        }
        Path relativeGroupFolderPath = FileService.createFolderPathForGroup(eGroup.getId());
        Path filePath = Paths.get(fileName);
        if(!pictureIsEmpty)
        {
            Mockito.when(fileService.storeFile(eq(relativeGroupFolderPath), any(MultipartFile.class))).thenReturn(filePath);
        }
        Mockito.when(groupRepository.save(eGroup)).thenReturn(eGroup);
        Group group = groupService.saveProfilePictureWithAcl(eGroup, picture);
        URI expectedUri = new URI(filePath.toString());
        assertEquals(expectedUri, group.getProfilePictureUri());
    }

    //GS.SPP.1
    @Test
    public void saveProfilePicture() throws FileStorageException, FileEmptyException, URISyntaxException, IOException
    {
        boolean picturePathIsNull = false;
        boolean pictureIsEmpty = false;
        boolean userHasAuth = true;
        saveProfilePictureBase(picturePathIsNull, pictureIsEmpty, userHasAuth);
    }

    //GS.SPP.2
    @Test
    public void saveProfilePicturePicturePathIsNull() throws FileStorageException, FileEmptyException, URISyntaxException, IOException
    {
        boolean picturePathIsNull = true;
        boolean pictureIsEmpty = false;
        boolean userHasAuth = true;
        saveProfilePictureBase(picturePathIsNull, pictureIsEmpty, userHasAuth);
    }
}
