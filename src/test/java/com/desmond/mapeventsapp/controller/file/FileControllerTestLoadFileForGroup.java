package com.desmond.mapeventsapp.controller.file;

import org.junit.Test;

public class FileControllerTestLoadFileForGroup extends FileControllerTestBase 
{
    //FC.LFFG.1
    @Test
    public void loadFileForGroup() throws Exception
    {
        long groupId = 3l;
        String filename = "testFile123";
        String url = String.format("/files/groups/%d/%s", groupId, filename);
        boolean fileExists = true;
        int eStatus = 200;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFG.2
    @Test
    public void loadFileForGroupFileDoesNotExist() throws Exception
    {
        long groupId = 3l;
        String filename = "testFile123";
        String url = String.format("/files/groups/%d/%s", groupId, filename);
        boolean fileExists = false;
        int eStatus = 404;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFG.3
    @Test
    public void loadFileForGroupFilenameNull() throws Exception
    {
        long groupId = 3l;
        String filename = "null";
        String url = String.format("/files/groups/%d/%s", groupId, filename);
        boolean fileExists = false;
        int eStatus = 400;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFG.5
    @Test
    public void loadFileForGroupGroupIdIsNull() throws Exception
    {
        String filename = "testFile123";
        String url = String.format("/files/groups/null/%s", filename);
        boolean fileExists = false;
        int eStatus = 400;
        loadFileBase(url, fileExists, eStatus);
    }
}
