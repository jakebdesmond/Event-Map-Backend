package com.desmond.mapeventsapp.service.user;

import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.FileService;
import com.desmond.mapeventsapp.service.UserService;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@Import(UserServiceTestConfiguration.class)
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
public abstract class UserServiceBase
{
    @Autowired
    protected UserService userService;

    @MockBean
    protected UserRepository userRepository;

    @MockBean
    protected FileService fileService;

    @MockBean
    protected PermissionService permissionService;
}
