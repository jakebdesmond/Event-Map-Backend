package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.validation.StringIsNotValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.io.FileNotFoundException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@RestController
@RequestMapping(FileController.ROOT_ENDPOINT)
@Validated
public class FileController
{
    public static final String ROOT_ENDPOINT = "/files";

    @Autowired
    private FileService fileService;

    public static String createLocalFilePath(String filename, String fileOwnerSubPath)
    {
        return String.format("/files/%s/%s", fileOwnerSubPath, filename);
    }

    //add ACL to files if these files ever become sensitive (anything other than profile pictures)
    @GetMapping("/users/{username}/{fileName}")
    public Resource loadFileForUser(@PathVariable @NotBlank @StringIsNotValue(invalidValue = "null") String username, @PathVariable @NotBlank @StringIsNotValue(invalidValue = "null") String fileName) throws FileNotFoundException, URISyntaxException
    {
        Path userFolderPath = FileService.createFolderPathForUser(username);
        Path filePath = Paths.get(userFolderPath.toString(), fileName);
        URI uri = new URI(filePath.toString());
        return fileService.loadFile(uri);
    }

    //add ACL to files if these files ever become sensitive (anything other than profile pictures)
    @GetMapping("/groups/{groupId}/{fileName}")
    public Resource loadFileForGroup(@PathVariable long groupId, @PathVariable @NotBlank @StringIsNotValue(invalidValue = "null") String fileName) throws FileNotFoundException, URISyntaxException
    {
        Path groupFolderPath = FileService.createFolderPathForGroup(groupId);
        Path filePath = Paths.get(groupFolderPath.toString(), fileName);
        URI uri = new URI(filePath.toString());
        return fileService.loadFile(uri);
    }

    //add ACL to files if these files ever become sensitive (anything other than profile pictures)
    @GetMapping("/events/{eventId}/{fileName}")
    public Resource loadFileForEvent(@PathVariable long eventId, @PathVariable @NotBlank @StringIsNotValue(invalidValue = "null") String fileName) throws FileNotFoundException, URISyntaxException
    {
        Path eventFolderPath = FileService.createFolderPathForEvent(eventId);
        Path filePath = Paths.get(eventFolderPath.toString(), fileName);
        URI uri = new URI(filePath.toString());
        return fileService.loadFile(uri);
    }
}
