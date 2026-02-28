package com.desmond.mapeventsapp.configuration;

import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.service.filestorage.IFileStore;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("integration-testing")
public class InMemoryFileStore implements IFileStore
{
    private Map<String, byte[]> fileMap;

    @Override
    public String storeFile(Path storageFolder, String filename, String contentType, InputStream inputStream, long size) throws FileStorageException, URISyntaxException {
        if(fileMap == null)
        {
            fileMap = new HashMap<>();
        }
        byte[] bytes = new byte[new Long(size).intValue()];
        try{
            inputStream.read(bytes);
            fileMap.put(filename, bytes);
            return filename;
        }
        catch(Exception e)
        {
            throw new FileStorageException("error storing file in memory");
        }
    }

    @Override
    public Resource loadFile(URI uri) throws FileNotFoundException, URISyntaxException
    {
        if(fileMap != null)
        {
            if(!fileMap.containsKey(uri.toString()))
            {
                throw new FileNotFoundException("filename does not exist in memory store");
            }
            byte[] bytes = fileMap.get(uri.toString());
            return new ByteArrayResource(bytes);
        }
        return null;
    }
}
