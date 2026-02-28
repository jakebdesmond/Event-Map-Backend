package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.persistence.repository.GroupJoinRequestRepository;
import com.desmond.mapeventsapp.persistence.repository.GroupRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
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

@Import(GroupServiceTestConfiguration.class)
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
public abstract class GroupServiceTestBase
{
    @Autowired
    protected GroupService groupService;

    @MockBean
    protected GroupRepository groupRepository;

    @MockBean
    protected GroupJoinRequestRepository groupJoinRequestRepository;

    @MockBean
    protected UserRepository userRepository;

    @MockBean
    protected NotificationService notificationService;

    @MockBean
    protected PermissionService permissionService;

    @MockBean
    protected AclPermissionEvaluator permissionEvaluator;

    @MockBean
    protected FileService fileService;
}
