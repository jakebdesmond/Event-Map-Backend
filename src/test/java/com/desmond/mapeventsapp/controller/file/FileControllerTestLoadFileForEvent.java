package com.desmond.mapeventsapp.controller.file;

import org.junit.Test;

public class FileControllerTestLoadFileForEvent extends FileControllerTestBase
{
    //FC.LFFE.1
    @Test
    public void loadFileForEvent() throws Exception
    {
        long eventId = 4l;
        String filename = "testFile123";
        String url = String.format("/files/events/%d/%s", eventId, filename);
        boolean fileExists = true;
        int eStatus = 200;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFE.2
    @Test
    public void loadFileForEventFileDoesNotExist() throws Exception
    {
        long eventId = 4l;
        String filename = "testFile123";
        String url = String.format("/files/events/%d/%s", eventId, filename);
        boolean fileExists = false;
        int eStatus = 404;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFE.3
    @Test
    public void loadFileForEventFilenameNull() throws Exception
    {
        long eventId = 4l;
        String filename = "null";
        String url = String.format("/files/events/%d/%s", eventId, filename);
        boolean fileExists = false;
        int eStatus = 400;
        loadFileBase(url, fileExists, eStatus);
    }

    //FC.LFFE.4
    @Test
    public void loadFileForEventEventIdIsNull() throws Exception
    {
        String filename = "testFile123";
        String url = String.format("/files/events/null/%s", filename);
        boolean fileExists = false;
        int eStatus = 400;
        loadFileBase(url, fileExists, eStatus);
    }
}
