package com.desmond.mapeventsapp.security.acl.service.notification;

import com.desmond.mapeventsapp.helpers.NotificationGenerator;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.repository.NotificationRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.NotificationService;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.acls.model.Permission;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

//Testing all acl-secured methods
@RunWith(SpringRunner.class)
//@SpringBootTest starts up a full Spring Context for testing
@SpringBootTest
@ActiveProfiles("integration-testing")
public abstract class NotificationServiceAcl
{
    protected static final String USERNAME = "testUser123";
    protected static final String USERNAME1 = "testUser456";

    @Autowired
    protected NotificationService notificationService;

    @Autowired
    protected NotificationRepository notificationRepository;

    @Autowired
    protected PermissionService permissionService;

    @Autowired
    protected UserRepository userRepository;

    protected User createUserAndSave(String username)
    {
        User user = UserGenerator.generateValidUser(username, "password", "email@email.com", "role");
        return userRepository.save(user);
    }

    protected Notification createNotificationAndSave(User user, Permission userPermission)
    {
        Notification notification = NotificationGenerator.generateNotificationWithoutId(user);
        notificationRepository.save(notification);
        if(userPermission != null)
        {
            permissionService.addPermissionForUser(notification, userPermission, user.getUsername());
        }
        return notification;
    }
}
