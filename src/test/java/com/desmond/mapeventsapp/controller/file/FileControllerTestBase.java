package com.desmond.mapeventsapp.controller.file;

import com.desmond.mapeventsapp.controller.ControllerTestBase;
import com.desmond.mapeventsapp.controller.FileController;
import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.persistence.repository.GroupRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.service.UserDetailsServiceImpl;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import java.io.FileNotFoundException;
import java.net.URI;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FileController.class)
public abstract class FileControllerTestBase extends ControllerTestBase
{
    @Autowired
    protected MockMvc mockMvc;

    @MockBean
    protected FileService fileService;

    protected void loadFileBase(String url, boolean fileExists, int eStatus) throws Exception
    {
        String fileContent = "some xml";
        Resource resource = new ByteArrayResource(fileContent.getBytes());
        if(fileExists)
        {
            Mockito.when(fileService.loadFile(any(URI.class))).thenReturn(resource);
        }
        else
        {
            Mockito.when(fileService.loadFile(any(URI.class))).thenThrow(FileNotFoundException.class);
        }


        String body = mockMvc.perform(get(url))
                .andExpect(status().is(eStatus))
                .andReturn()
                .getResponse().getContentAsString();
        assertEquals(fileExists ? fileContent : "", body);
    }
}
