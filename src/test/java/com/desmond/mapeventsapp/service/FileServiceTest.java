package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.configuration.FileServiceTestConfiguration;
import com.desmond.mapeventsapp.configuration.TestPropertiesLoader;
import com.desmond.mapeventsapp.configuration.properties.FileStorageProperties;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.service.filestorage.IFileStore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.ConfigFileApplicationContextInitializer;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;


import static junit.framework.TestCase.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static junit.framework.TestCase.assertTrue;

@RunWith(SpringRunner.class)
@ContextConfiguration(classes = {TestPropertiesLoader.class, FileServiceTestConfiguration.class}, initializers = ConfigFileApplicationContextInitializer.class)
@ActiveProfiles("test")
public class FileServiceTest
{
    @Autowired
    private FileService fileService;

    @Autowired
    private FileStorageProperties fileStorageProperties;

    @MockBean
    private IFileStore fileStore;

    //FS.SF.1
    @Test
    public void storeFile() throws URISyntaxException, FileStorageException, IOException
    {
        String fileName = "fileName";
        MockMultipartFile file = new MockMultipartFile(fileName, "filename", "text/plain", "some xml".getBytes());
        Path relativeStoragePath = Paths.get("users", "username");
        Path storageFolderPath = Paths.get(fileStorageProperties.getRootFolder(), relativeStoragePath.toString());
        Mockito.when(fileStore.storeFile(eq(storageFolderPath), eq(file.getOriginalFilename()), eq(file.getContentType()), any(InputStream.class), eq(file.getSize()))).thenReturn(fileName);
        Path eFilePath = FileService.createFilePath(relativeStoragePath.toString(), fileName);
        Path aFilePath = fileService.storeFile(relativeStoragePath, file);
        assertEquals(eFilePath, aFilePath);
    }
}
