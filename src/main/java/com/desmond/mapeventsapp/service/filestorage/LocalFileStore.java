package com.desmond.mapeventsapp.service.filestorage;

import com.desmond.mapeventsapp.service.exception.FileStorageException;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

//this class is configured to save to the local hard drive
@Service
@Profile("local")
public class LocalFileStore implements IFileStore
{
    @Override
    public String storeFile(Path storageFolder, String filename, String contentType, InputStream inputStream, long size) throws FileStorageException, URISyntaxException
    {
        URI uri = new URI(String.format("file:///%s/%s", storageFolder.toString(), filename));
        try {
            Files.createDirectories(storageFolder);
        } catch (Exception e) {
            throw new FileStorageException(e.getMessage());
        }
        try
        {
            Files.copy(inputStream, Paths.get(uri), StandardCopyOption.REPLACE_EXISTING);
            return filename;
        }
        catch(IOException e)
        {
            throw new FileStorageException(String.format("Could not store file %s. Please try again.", filename));
        }
    }

    @Override
    public Resource loadFile(URI uri) throws FileNotFoundException, URISyntaxException
    {
        try {
            //what form should this be in? I am passing in profilePictureUri
            URI fullUri = new URI(String.format("file://%s", uri.toString()));
            Resource resource = new UrlResource(fullUri);
            if(resource.exists())
            {
                return resource;
            }
            else
            {
                throw new FileNotFoundException(String.format("File not found: %s", fullUri.getPath()));
            }
        } catch (MalformedURLException e) {
            throw new FileNotFoundException(String.format("File not found: %s", uri.getPath()));
        }
    }
}
