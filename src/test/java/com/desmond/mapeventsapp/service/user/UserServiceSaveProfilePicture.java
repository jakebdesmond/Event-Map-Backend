package com.desmond.mapeventsapp.service.user;

import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

public class UserServiceSaveProfilePicture extends UserServiceBase
{
    //US.SPP.1
    @Test
    public void saveProfilePicture() throws FileStorageException, URISyntaxException, IOException
    {
        User user = new User(UserGenerator.generateUserDto());
        String originalFileName = "picture";
        MockMultipartFile picture = new MockMultipartFile("file", originalFileName, "text/plain", "some xml".getBytes());
        user.setProfilePictureUri(null);
        Path relativeUserFolderPath = FileService.createFolderPathForUser(user.getUsername());
        Path filePath = Paths.get(originalFileName);
        URI expectedUri = new URI(filePath.toString());
        Mockito.when(fileService.storeFile(relativeUserFolderPath, picture)).thenReturn(filePath);
        Mockito.when(userRepository.save(user)).thenReturn(user);
        User result = userService.saveProfilePicture(user, picture);
        assertNotNull(result);
        assertEquals(expectedUri, result.getProfilePictureUri());
    }

    //US.SPP.2
    @Test
    public void saveProfilePicturePictureIsNull() throws FileStorageException, URISyntaxException, IOException
    {
        User user = new User(UserGenerator.generateUserDto());
        String originalFileName = "picture";
        MockMultipartFile picture = null;
        user.setProfilePictureUri(null);
        Path relativeUserFolderPath = FileService.createFolderPathForUser(user.getUsername());
        Path filePath = Paths.get(originalFileName);
        URI expectedUri = new URI(filePath.toString());
        Mockito.when(fileService.storeFile(relativeUserFolderPath, picture)).thenReturn(filePath);
        Mockito.when(userRepository.save(user)).thenReturn(user);
        User result = userService.saveProfilePicture(user, picture);
        assertNull(result);
    }

    //US.SPP.3
    @Test
    public void saveProfilePictureProfilePicturePathNotNull() throws FileStorageException, URISyntaxException, IOException
    {
        User user = new User(UserGenerator.generateUserDto());
        String originalFileName = "picture";
        MockMultipartFile picture = new MockMultipartFile("file", originalFileName, "text/plain", "some xml".getBytes());
        Path relativeUserFolderPath = FileService.createFolderPathForUser(user.getUsername());
        Path filePath = Paths.get(originalFileName);
        URI expectedUri = new URI(filePath.toString());
        user.setProfilePictureUri(expectedUri);
        Mockito.when(fileService.storeFile(relativeUserFolderPath, picture)).thenReturn(filePath);
        Mockito.when(userRepository.save(user)).thenReturn(user);
        User result = userService.saveProfilePicture(user, picture);
        assertNotNull(result);
        assertEquals(expectedUri, result.getProfilePictureUri());
    }

    //US.SPP.4
    @Test
    public void saveProfilePictureProfileUserIsNull() throws FileStorageException, URISyntaxException, IOException
    {
        User user = null;
        String originalFileName = "picture";
        MockMultipartFile picture = new MockMultipartFile("file", originalFileName, "text/plain", "some xml".getBytes());
        Path relativeUserFolderPath = FileService.createFolderPathForUser("");
        URI expectedUri = new URI(String.format("%s/%s", relativeUserFolderPath.toString(), originalFileName));
        Path filePath = Paths.get(originalFileName);
        Mockito.when(fileService.storeFile(relativeUserFolderPath, picture)).thenReturn(filePath);
        User result = userService.saveProfilePicture(user, picture);
        assertNull(result);
    }
}
