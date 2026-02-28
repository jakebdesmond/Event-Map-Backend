package com.desmond.mapeventsapp.security.acl.service.event;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.repository.*;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.EventService;
import com.desmond.mapeventsapp.service.GroupService;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

//Testing all acl-secured methods
@RunWith(SpringRunner.class)
//@SpringBootTest starts up a full Spring Context for testing
@SpringBootTest
@ActiveProfiles("integration-testing")
public abstract class EventServiceAclTest
{
    protected static final String USERNAME = "testUser123";
    protected static final String USERNAME1 = "testUser456";

    @Autowired
    protected EventService eventService;

    @Autowired
    protected GroupService groupService;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected PermissionService permissionService;

    @Autowired
    protected MessageBoardRepository messageBoardRepository;

    @Autowired
    protected EventMessageBoardManagerRepository eventMessageBoardManagerRepository;

    @Autowired
    protected EventRepository eventRepository;

    @Autowired
    protected GroupRepository groupRepository;

    protected User createUserAndSave(String username)
    {
        User user = UserGenerator.generateValidUser(username, "password", "email@email.com", "role");
        userRepository.save(user);
        permissionService.addPermissionForUser(user, BasePermission.ADMINISTRATION, user.getUsername());
        return user;
    }

    protected EventOwner createGroupAndAddPermission(Permission permission, User sessionUser)
    {
        Group groupOwner = GroupGenerator.generateValidGroup(sessionUser, "testGroup123", "description", Group.PrivacyPolicies.PRIVATE);
        groupRepository.save(groupOwner);
        if(permission != null)
        {
            permissionService.addPermissionForUser(groupOwner, permission, sessionUser.getUsername());
        }
        return groupOwner;
    }

    protected Event createEventAndSave(EventOwner eventOwner, Event.EventAuthorization eventAuthorization, Permission permission, String username)
    {
        EventDto dto = EventGenerator.createEventDto();
        dto.setEventAuthorization(eventAuthorization.toString());
        Event event = EventService.saveEvent(dto, eventOwner, eventRepository, permissionService);
        permissionService.addParentAclForEntity(event, eventOwner);
        if(permission != null)
        {
            permissionService.addPermissionForUser(event, permission, username);
        }
        return event;
    }

    protected Event permissionOrPublicBase(Permission permissionOnTarget, Permission permissionOnParent, boolean eventIsPrivate, User user)
    {
        EventOwner eventOwner = createGroupAndAddPermission(permissionOnParent, user);
        Event.EventAuthorization eventAuthorization = eventIsPrivate ? Event.EventAuthorization.PRIVATE : Event.EventAuthorization.PUBLIC;
        Event event = createEventAndSave(eventOwner, eventAuthorization, permissionOnTarget, user.getUsername());
        return event;
    }
}
