package com.desmond.mapeventsapp.service.filestorage;

import com.desmond.mapeventsapp.service.exception.FileStorageException;

import org.springframework.core.io.Resource;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;

public interface IFileStore
{
    String storeFile(Path storageFolder, String filename, String contentType, InputStream inputStream, long size) throws FileStorageException, URISyntaxException;
    Resource loadFile(URI uri) throws FileNotFoundException, URISyntaxException;
}
