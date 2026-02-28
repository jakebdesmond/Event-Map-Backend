package com.desmond.mapeventsapp.controller.file;

import org.junit.Test;

public class FileControllerTestLoadFileForUser extends FileControllerTestBase
{
    //FC.LFFU.1
    @Test
    public void loadFileForUser() throws Exception
    {
        String username = "testUser123";
        String filename = "testFile123";
        String url = String.format("/files/users/%s/%s", username, filename);
        boolean fileExists = true;
        int eStatus = 200;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFU.2
    @Test
    public void loadFileForUserFileDoesNotExist() throws Exception
    {
        String username = "testUser123";
        String filename = "testFile123";
        String url = String.format("/files/users/%s/%s", username, filename);
        boolean fileExists = false;
        int eStatus = 404;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFU.3
    @Test
    public void loadFileForUserFilenameNull() throws Exception
    {
        String username = "testUser123";
        String filename = "null";
        String url = String.format("/files/users/%s/%s", username, filename);
        boolean fileExists = false;
        int eStatus = 400;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFU.4
    @Test
    public void loadFileForUserUsernameIsNull() throws Exception
    {
        String username = "null";
        String filename = "testFile123";
        String url = String.format("/files/users/%s/%s", username, filename);
        boolean fileExists = false;
        int eStatus = 400;
        loadFileBase(url, fileExists, eStatus);
    }
}
