package com.desmond.mapeventsapp.controller.group;

import com.desmond.mapeventsapp.controller.ControllerTestBase;
import com.desmond.mapeventsapp.controller.GroupController;
import com.desmond.mapeventsapp.controller.helpers.UserMockHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.persistence.repository.GroupRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.*;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.JwtException;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import javax.persistence.EntityNotFoundException;

@WebMvcTest(GroupController.class)
public abstract class GroupControllerTestBase extends ControllerTestBase
{
    @Autowired
    protected MockMvc mockMvc;

    @MockBean
    protected UserService userService;

    @MockBean
    protected EventService eventService;

    @MockBean
    protected NotificationService notificationService;

    protected User createSessionUserAndMock(String username, long userId) throws UserDoesNotExistException, JwtException
    {
        return UserMockHelper.createSessionUserAndMock(userService, username, userId);
    }

    protected void mockFindById(Group group, long groupId, boolean groupExists)
    {
        if(groupExists)
        {
            Mockito.when(groupService.findById(groupId)).thenReturn(group);
        }
        else
        {
            Mockito.when(groupService.findById(groupId)).thenThrow(EntityNotFoundException.class);
        }
    }
}
