package com.desmond.mapeventsapp.security.acl.service.group;

import com.desmond.mapeventsapp.helpers.GroupGenerator;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupJoinRequest;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.repository.GroupJoinRequestRepository;
import com.desmond.mapeventsapp.persistence.repository.GroupRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.GroupService;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

//Testing all acl-secured methods
@RunWith(SpringRunner.class)
//@SpringBootTest starts up a full Spring Context for testing
@SpringBootTest
@ActiveProfiles("integration-testing")
public abstract class GroupServiceAclTest
{
    @Autowired
    protected GroupService groupService;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected GroupRepository groupRepository;

    @Autowired
    protected PermissionService permissionService;

    @Autowired
    protected GroupJoinRequestRepository groupJoinRequestRepository;

    protected User createUserAndSave(String username)
    {
        User user = UserGenerator.generateValidUser(username, "password", "email@email.com", "role");
        return userRepository.save(user);
    }

    protected Group createGroupAndSave(User owner)
    {
        if(owner == null)
        {
            owner = createUserAndSave("owner");
        }
        GroupDto groupDto = GroupGenerator.createGroupDto();
        return groupService.createGroupForIntegrationTests(groupDto, owner);
    }

    protected GroupJoinRequest createGroupJoinRequestAndSave(Group group, User user)
    {
        GroupJoinRequest groupJoinRequest = GroupJoinRequest.builder().group(group).sessionUser(user).build();
        return groupJoinRequestRepository.save(groupJoinRequest);
    }
}
