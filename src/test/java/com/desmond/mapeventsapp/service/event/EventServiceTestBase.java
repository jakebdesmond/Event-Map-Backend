package com.desmond.mapeventsapp.service.event;

import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.EventService;
import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.service.NotificationService;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ActiveProfiles("test")
@Import(EventServiceTestConfiguration.class)
public abstract class EventServiceTestBase
{
    @Autowired
    protected EventService eventService;

    @MockBean
    protected GroupService groupService;

    @MockBean
    protected EventRepository eventRepository;

    @MockBean
    protected FileService fileService;

    @MockBean
    protected AclPermissionEvaluator permissionEvaluator;

    @MockBean
    protected PermissionService permissionService;

    @MockBean
    protected NotificationService notificationService;
}
