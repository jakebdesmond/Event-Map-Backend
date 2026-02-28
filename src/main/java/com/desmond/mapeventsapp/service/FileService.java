package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.configuration.properties.FileStorageProperties;
import com.desmond.mapeventsapp.controller.FileController;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.service.filestorage.IFileStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileService
{
    @Autowired
    private IFileStore fileStore;

    private FileStorageProperties fileStorageProperties;

    public static Path createFilePath(String relativeStoragePath, String filename)
    {
        return Paths.get(FileController.ROOT_ENDPOINT, relativeStoragePath, filename);
    }

    public FileService(FileStorageProperties fileStorageProperties)
    {
        this.fileStorageProperties = fileStorageProperties;
    }

    public Path storeFile(@NotNull Path relativeStoragePath, @NotNull MultipartFile file) throws FileStorageException, IOException, URISyntaxException
    {
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        if(originalFilename == null || originalFilename == "")
        {
            throw new FileStorageException("File name must not be blank.");
        }
        String fileName = fileStore.storeFile(storagePath(relativeStoragePath), originalFilename, file.getContentType(), file.getInputStream(), file.getSize());
        return createFilePath(relativeStoragePath.toString(), fileName);
    }

    public Resource loadFile(URI fileURI) throws FileNotFoundException, URISyntaxException
    {
        Path filePath = storagePath(Paths.get(fileURI.getPath()));
        return fileStore.loadFile(new URI(filePath.toString()));
    }

    public Path storagePath(Path relativeStoragePath)
    {
        return Paths.get(fileStorageProperties.getRootFolder(), relativeStoragePath.toString());
    }

    public static Path createFolderPathForUser(String username)
    {
        final String userPathBase = "/users";
        return Paths.get(userPathBase, username);
    }

    public static Path createFolderPathForGroup(long id)
    {
        final String groupPathBase = "/groups";
        return Paths.get(groupPathBase, new Long(id).toString());
    }

    public static Path createFolderPathForEvent(long id)
    {
        final String eventPathBase = "/events";
        return Paths.get(eventPathBase, new Long(id).toString());
    }
}
