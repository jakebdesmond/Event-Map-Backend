package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.controller.exception.UserNotLoggedInException;
import com.desmond.mapeventsapp.hateoas.EventResource;
import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.hateoas.UserResource;
import com.desmond.mapeventsapp.persistence.dto.ChangeMembershipResponseOperation;
import com.desmond.mapeventsapp.persistence.dto.GroupChangeMembershipOperationsDto;
import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.service.AuthenticationService;
import com.desmond.mapeventsapp.service.EventService;
import com.desmond.mapeventsapp.service.GroupService;
import com.desmond.mapeventsapp.service.UserService;
import com.desmond.mapeventsapp.service.exception.*;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Resource;
import org.springframework.hateoas.Resources;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import java.security.Principal;
import java.util.Collection;
import java.util.Map;

@RestController
@Validated
@RequestMapping("/groups")
@Slf4j
public class GroupController
{
    @Autowired
    private GroupService groupService;

    @Autowired
    private UserService userService;

    @Autowired
    private EventService eventService;

    @GetMapping
    public Resources<GroupResource> findAllGroups()
    {
        User sessionUser = userService.findSessionUser();
        Iterable<Group> groups = groupService.allGroups();
        Iterable<GroupResource> groupResources = groupService.createGroupResourcesWithAcl(groups, sessionUser);
        return new Resources<>(groupResources);
    }

    @GetMapping("/{groupId}")
    public GroupResource findGroup(@PathVariable long groupId) throws JwtException, EntityNotFoundException, UserDoesNotExistException
    {
        User sessionUser = userService.findSessionUser();
        Group group = groupService.findById(groupId);
        return createGroupResource(group, sessionUser);
    }

    @GetMapping("{groupId}/messageBoard")
    public Resource<MessageBoard> messageBoard(@PathVariable long groupId) throws JwtException, EntityNotFoundException
    {
        Group group = groupService.findById(groupId);
        MessageBoard messageBoard = groupService.findGroupMessageBoardWithAcl(group);
        if(messageBoard != null)
        {
            return new Resource<>(messageBoard);
        }
        return null;
    }

    @PostMapping
    public GroupResource createGroup(@RequestBody @Valid GroupDto groupDto) throws UserNotLoggedInException, UserDoesNotExistException
    {
        User sessionUser = userService.findSessionUser();
        try
        {
            Group group = groupService.createGroupWithAuthentication(groupDto, sessionUser);
            return new GroupResource(group, sessionUser);
        }
        catch(AccessDeniedException ade)
        {
            throw new UserNotLoggedInException(String.format("The user must be logged-in to access this resource.\n%s", ade.getMessage()));
        }
    }

    @PostMapping("/{groupId}/profile_picture")
    public GroupResource uploadProfilePicture(@PathVariable long groupId, @RequestParam("file") MultipartFile file)
            throws FileStorageException, JwtException, EntityNotFoundException
    {
        User sessionUser = userService.findSessionUser();
        Group group = groupService.findById(groupId);
        groupService.saveProfilePictureWithAcl(group, file);
        return createGroupResource(group, sessionUser);
    }

    @GetMapping("/{groupId}/owner")
    public UserResource groupOwner(@PathVariable long groupId) throws JwtException, AccessDeniedException, EntityNotFoundException
    {
        Group group = groupService.findById(groupId);
        User groupOwner = groupService.findGroupOwnerWithAcl(group);
        if(groupOwner != null)
        {
            return new UserResource(groupOwner);
        }
        return null;
    }

    //auth rules: only return this list if user
    @GetMapping("/{groupId}/members")
    public Resources<GroupUser> members(@PathVariable long groupId) throws EntityNotFoundException, AccessDeniedException
    {
        Group group = groupService.findById(groupId);
        Collection<GroupUser> groupMembers = groupService.findAllGroupMembersWithAcl(group);
        if(groupMembers != null)
        {
            return new Resources<>(groupMembers);
        }
        return null;
    }

    @GetMapping("/{groupId}/open_join_requests")
    public Resources<GroupJoinRequest> openJoinRequests(@PathVariable long groupId) throws JwtException, EntityNotFoundException, AccessDeniedException
    {
        Group group = groupService.findById(groupId);
        Collection<GroupJoinRequest> groupJoinRequests = groupService.findGroupJoinRequestsWithAcl(group);
        if(groupJoinRequests != null)
        {
            return new Resources<>(groupJoinRequests);
        }
        return null;
    }

    //need to filter these using eventService
    @GetMapping("/{groupId}/events")
    public Resources<EventResource> allGroupEvents(@PathVariable long groupId, @RequestHeader Map<String, String> headers) throws JwtException, UserDoesNotExistException, EntityNotFoundException
    {
        User sessionUser = userService.findSessionUser();
        Group group = groupService.findById(groupId);
        Collection<Event> events = eventService.findEventsByOwner(group);
        Iterable<EventResource> eventResources = eventService.createEventResourcesWithAcl(events, sessionUser);
        return new Resources<>(eventResources);
    }

    //will one day have an endpoint to allow one user to change the membership of another user. this method should be combined with that one.
    @PostMapping("/{groupId}/members")
    public GroupResource alterMembership(@RequestBody @Valid GroupChangeMembershipOperationsDto dto,
                                         @PathVariable long groupId) throws JwtException, EntityNotFoundException
    {
        User sessionUser = userService.findSessionUser();
        Group group = groupService.findById(groupId);
        group = groupService.changeMembership(GroupService.ChangeMembershipLevelOperations.valueOf(dto.getGroupChangeMembershipOperationString()), group, sessionUser);
        return createGroupResource(group, sessionUser);
    }

    @PostMapping("/{groupId}/requests/{requestId}")
    public GroupResource alterMembershipRequest(@RequestBody @Valid ChangeMembershipResponseOperation dto,
                                                @PathVariable long groupId, @PathVariable long requestId) throws EntityNotFoundException
    {
        User sessionUser = userService.findSessionUser();
        Group group = groupService.findById(groupId);
        group = groupService.alterMembershipRequestWithAcl(group, requestId, GroupService.ChangeMembershipResponseOperations.valueOf(dto.getChamgeMembershipResponseOperationString()));
        return createGroupResource(group, sessionUser);
    }

    private GroupResource createGroupResource(Group group, User sessionUser)
    {
        GroupResource groupResource;
        try {
            groupResource = groupService.createGroupResourceWithAcl(group, sessionUser);
        } catch(AccessDeniedException e) {
            groupResource = groupService.createGroupResourceUnsecured(group, sessionUser);
        }
        return groupResource;
    }
}
