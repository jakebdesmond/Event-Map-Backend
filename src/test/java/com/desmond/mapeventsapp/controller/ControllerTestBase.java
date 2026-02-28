package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.persistence.repository.*;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.service.UserDetailsServiceImpl;
import org.junit.runner.RunWith;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ActiveProfiles("test")
public abstract class ControllerTestBase
{
    //need the repositories because they exist in MapEventsAppApplication.java
    @MockBean
    protected UserRepository userRepository;

    @MockBean
    protected GroupRepository groupRepository;

    @MockBean
    protected EventRepository eventRepository;

    @MockBean
    protected MessageBoardRepository messageBoardRepository;

    @MockBean
    protected PermissionService permissionServiceM;

    @MockBean
    protected GroupService groupService;

    @MockBean
    protected UserDetailsServiceImpl userDetailsService;

    @MockBean
    protected EventMessageBoardManagerRepository eventMessageBoardManagerRepository;

    @MockBean
    protected GroupMessageBoardManagerRepository groupMessageBoardManagerRepository;
}
