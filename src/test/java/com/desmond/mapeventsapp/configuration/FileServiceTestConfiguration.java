package com.desmond.mapeventsapp.configuration;

import com.desmond.mapeventsapp.configuration.properties.FileStorageProperties;
import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class FileServiceTestConfiguration
{
    @Autowired
    private FileStorageProperties fileStorageProperties;

    @Bean
    public FileService fileService() throws FileStorageException
    {
        return new FileService(fileStorageProperties);
    }
}
