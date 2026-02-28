package com.desmond.mapeventsapp.security.acl.service.messageboard;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.IEntity;
import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoardManager;
import com.desmond.mapeventsapp.persistence.repository.EventMessageBoardManagerRepository;
import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.EventService;
import com.desmond.mapeventsapp.service.MessageBoardService;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.LinkedList;

//Testing all acl-secured methods
@RunWith(SpringRunner.class)
//@SpringBootTest starts up a full Spring Context for testing
@SpringBootTest
@ActiveProfiles("integration-testing")
public abstract class MessageBoardAclTest
{
    protected static final String USERNAME = "testUser123";
    protected static final String USERNAME1 = "testUser456";

    @Autowired
    protected MessageBoardService messageBoardService;

    @Autowired
    protected EventRepository eventRepository;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected PermissionService permissionService;

    protected User createUserAndSave(String username)
    {
        User user = UserGenerator.generateValidUser(username, "password", "email@email.com", "role");
        return userRepository.save(user);
    }

    protected MessageBoard createMessageBoardWithPermissionsAndSave(String username, boolean hasTargetAuth, boolean hasParentAuth, boolean mbIsPrivate)
    {
        // need to create a real event and save everything using eventRepository
        User owner = UserGenerator.generateValidUser("test", "tesT", "tesT", "test");
        owner.setNotifications(new LinkedList<>());
        userRepository.save(owner);
        Event event = EventService.saveEvent(EventGenerator.createEventDto(), owner, eventRepository, permissionService);
        MessageBoard mb = event.getMessageBoardManager().getMessageBoard();
        mb.setPrivacyPolicy(mbIsPrivate ? MessageBoard.PrivacyPolicies.PRIVATE : MessageBoard.PrivacyPolicies.PUBLIC);
        if(hasParentAuth)
        {
            permissionService.addPermissionForUser(event, BasePermission.READ, username);
        }
        if(hasTargetAuth)
        {
            permissionService.addPermissionForUser(mb, BasePermission.READ, username);
        }
        permissionService.addParentAclForEntity(mb, event);
        return mb;
    }
}
