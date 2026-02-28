package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.hateoas.GroupResource;
import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.GroupMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.repository.*;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.util.FrontendUrlMapper;
import com.desmond.mapeventsapp.util.NotificationTextBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class GroupService
{
    private static final String APPROVE = "approve";

    public enum ChangeMembershipLevelOperations
    {
        NONE,
        JOIN,
        LEAVE
    }

    public enum ChangeMembershipResponseOperations
    {
        NONE,
        APPROVE,
        DENY
    }

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupJoinRequestRepository groupJoinRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private AclPermissionEvaluator permissionEvaluator;

    @Autowired
    private FileService fileService;

    //should never return the entity to the user using this method. this method does not apply privacy
    public Group findById(long id) throws EntityNotFoundException
    {
        Group group = groupRepository.findById(id).orElse(null);
        if(group == null)
        {
            throw new EntityNotFoundException(String.format("Group with id %d was not found.", id));
        }
        return group;
    }

    public Group findByGroupName(String groupName) throws EntityNotFoundException
    {
        Group group = groupRepository.findByGroupName(groupName);
        if(group == null)
        {
            throw new EntityNotFoundException(String.format("Group with group name %s was not found.", groupName));
        }
        return group;
    }

    public Iterable<Group> allGroups()
    {
        Iterable<Group> allGroups = groupRepository.findAll();
        return allGroups;
    }

    //Based on the GroupUser.MembershipLevels value provided, will add correct ACL permissions
    public void changeMembershipLevel(GroupUser.MembershipLevels newMembershipLevel, Group group, @NotNull User user)
    {
        //1. remove current permissions
        permissionService.removeAllPermissionsForUser(group, user.getUsername());
        //2. add new permissions
        if(newMembershipLevel == GroupUser.MembershipLevels.MEMBER || newMembershipLevel == GroupUser.MembershipLevels.ADMIN || newMembershipLevel == GroupUser.MembershipLevels.OWNER)
        {
            permissionService.addPermissionForUser(group, BasePermission.READ, user.getUsername());
            permissionService.addPermissionForUser(group, BasePermission.WRITE, user.getUsername());
            if(newMembershipLevel == GroupUser.MembershipLevels.ADMIN || newMembershipLevel == GroupUser.MembershipLevels.OWNER)
            {
                permissionService.addPermissionForUser(group, BasePermission.DELETE, user.getUsername());
                permissionService.addPermissionForUser(group, BasePermission.CREATE, user.getUsername());
                //need to either create my own permissions or have additional logic for checking if sessionUser is the owner
                permissionService.addPermissionForUser(group, BasePermission.ADMINISTRATION, user.getUsername());
                /*if(newMembershipLevel == GroupUser.MembershipLevels.OWNER)
                {
                }*/
            }
        }
    }

    //test that correct info is hidden. probably in GroupEntityTest
    public GroupResource createGroupResourceUnsecured(@NotNull Group group, @Nullable User sessionUser)
    {
        Group unsecuredGroup = group.createUnsecuredView();
        return GroupResource.createGroupResourceUnsecured(unsecuredGroup, sessionUser);
    }

    //called from outside GroupService
    public Group changeMembership(ChangeMembershipLevelOperations changeOperation, Group group, User user)
    {
        switch(changeOperation)
        {
            case JOIN:
                if(group.getPrivacyPolicy() == Group.PrivacyPolicies.PRIVATE)
                {
                    GroupJoinRequest groupJoinRequest = GroupJoinRequest.builder().group(group).sessionUser(user).build();
                    groupJoinRequestRepository.save(groupJoinRequest);

                    String notificationMessage = NotificationTextBuilder.userRequestToJoinGroupText(user, group);
                    String joinRequestLink = FrontendUrlMapper.groupJoinRequestUrl((group));
                    notificationService.createNotification(notificationMessage, group.getOwner(), joinRequestLink, Notification.NotificationTypes.GROUP_JOIN_REQUEST, group.getId());
                }
                else
                {
                    if(!group.containsMember(user))
                    {
                        addGroupMember(group, user);
                        //notify requesting user
                        String groupMembersLink = FrontendUrlMapper.groupMembersUrl((group));
                        String newUserNotificationMessage = NotificationTextBuilder.userHasJoinedGroupText(group);
                        notificationService.createNotification(newUserNotificationMessage, user, groupMembersLink, Notification.NotificationTypes.SELF_GROUP_JOIN, group.getId());
                        //notify group owner
                        String ownerNotificationMessage = NotificationTextBuilder.userHasJoinedGroupText(user, group);
                        notificationService.createNotification(ownerNotificationMessage, group.getOwner(), groupMembersLink, Notification.NotificationTypes.GROUP_JOIN, group.getId());
                    }
                }
                break;

            case LEAVE:
                //need to get reference to GroupUser
                if(group.userCanLeave(user))
                {
                    GroupUser groupUser = user.findGroupUserForGroup(group);
                    if(groupUser != null)
                    {
                        group.removeMember(groupUser);
                        groupRepository.save(group);
                    }
                }
                break;
        }
        return group;
    }

    public boolean userHasPermissionOrUserHasAdminOrGroupIsPublic(Group group, Permission permission)
    {
        boolean userHasAdmin = permissionEvaluator.hasPermission(SecurityContextHolder.getContext().getAuthentication(), group, BasePermission.ADMINISTRATION);
        boolean userHasPermission = permissionEvaluator.hasPermission(SecurityContextHolder.getContext().getAuthentication(), group, permission);
        boolean groupIsPublic = group.getPrivacyPolicy() == Group.PrivacyPolicies.PUBLIC;
        return userHasAdmin || userHasPermission || groupIsPublic;
    }

    //this is currently used for creating groups in integration testing. need a better solution
    public Group createGroupForIntegrationTests(@Valid GroupDto groupDto, @NotNull User owner) throws AccessDeniedException
    {
        MessageBoard messageBoard = new MessageBoard();
        Group group = new Group(groupDto, owner);
        GroupMessageBoardManager messageBoardManager = GroupMessageBoardManager.builder()
                .messageBoard(messageBoard)
                .group(group)
                .build();
        messageBoard.setPrivacyPolicy(group.getPrivacyPolicy() == Group.PrivacyPolicies.PUBLIC ? MessageBoard.PrivacyPolicies.PUBLIC : MessageBoard.PrivacyPolicies.PRIVATE);
        messageBoard.setMessageBoardManager(messageBoardManager);
        group.setMessageBoardManager(messageBoardManager);

        GroupUser groupUser = new GroupUser(group, group.getOwner(), GroupUser.MembershipLevels.ADMIN);
        group.addMember(groupUser);
        owner.addGroupsBelongingTo(groupUser);

        // save to db; cascade all
        group = groupRepository.save(group);

        changeMembershipLevel(GroupUser.MembershipLevels.OWNER, group, owner);
        return group;
    }

    @PreAuthorize("isAuthenticated()")
    public Group createGroupWithAuthentication(@Valid GroupDto groupDto, @NotNull User owner) throws AccessDeniedException
    {
        MessageBoard messageBoard = new MessageBoard();
        Group group = new Group(groupDto, owner);
        GroupMessageBoardManager messageBoardManager = GroupMessageBoardManager.builder()
                .messageBoard(messageBoard)
                .group(group)
                .build();
        messageBoard.setPrivacyPolicy(group.getPrivacyPolicy() == Group.PrivacyPolicies.PUBLIC ? MessageBoard.PrivacyPolicies.PUBLIC : MessageBoard.PrivacyPolicies.PRIVATE);
        messageBoard.setMessageBoardManager(messageBoardManager);
        group.setMessageBoardManager(messageBoardManager);

        GroupUser groupUser = new GroupUser(group, group.getOwner(), GroupUser.MembershipLevels.ADMIN);
        group.addMember(groupUser);
        owner.addGroupsBelongingTo(groupUser);

        // save to db; cascade all
        group = groupRepository.save(group);

        changeMembershipLevel(GroupUser.MembershipLevels.OWNER, group, owner);
        permissionService.addParentAclForEntity(messageBoard, group);
        return group;
    }

    public Iterable<GroupResource> createGroupResourcesWithAcl(@NotNull Iterable<Group> groups, @Nullable User sessionUser) throws AccessDeniedException
    {
        List<GroupResource> groupResources = new ArrayList<>();
        for(Group group : groups)
        {
            if(userHasPermissionOrUserHasAdminOrGroupIsPublic(group, BasePermission.READ))
            {
                groupResources.add(createGroupResourceWithAcl(group, sessionUser));
            }
            else
            {
                groupResources.add(createGroupResourceUnsecured(group, sessionUser));
            }
        }
        return groupResources;
    }

    @PreAuthorize("hasPermission(#group, 'WRITE') or hasPermission(#group, 'ADMINISTRATION')")
    @Transactional
    public Group alterMembershipRequestWithAcl(@NotNull Group group, long requestId, ChangeMembershipResponseOperations operation) throws AccessDeniedException, EntityNotFoundException
    {
        GroupJoinRequest groupJoinRequest = groupJoinRequestRepository.findById(requestId).orElse(null);
        if(groupJoinRequest == null)
        {
            throw new EntityNotFoundException("The GroupJoinRequest could not be found");
        }
        User userRequestingToJoin = groupJoinRequest.getSessionUser();
        switch(operation)
        {
            case APPROVE:
                addGroupMember(group, userRequestingToJoin);
                groupJoinRequestRepository.deleteById(requestId);
                String approvalNotificationMessage = NotificationTextBuilder.groupJoinApprovalText(group);
                String groupMembersLink = FrontendUrlMapper.groupMembersUrl((group));
                notificationService.createNotification(approvalNotificationMessage, userRequestingToJoin, groupMembersLink, Notification.NotificationTypes.GROUP_JOIN_APPROVE, group.getId());
                break;

            case DENY:
                groupJoinRequestRepository.deleteById(requestId);
                String denyNotificationMessage = NotificationTextBuilder.groupJoinDenialText(group);
                String groupLink = FrontendUrlMapper.groupUrl(group);
                notificationService.createNotification(denyNotificationMessage, userRequestingToJoin, groupLink, Notification.NotificationTypes.GROUP_JOIN_DENY, group.getId());
                break;
        }
        return group;
    }

    @PreAuthorize("hasPermission(#group, 'WRITE') or hasPermission(#group, 'ADMINISTRATION')")
    public Group saveProfilePictureWithAcl(@NotNull Group group, @NotNull MultipartFile picture) throws FileStorageException, AccessDeniedException
    {
        Path relativeGroupFolderPath = FileService.createFolderPathForGroup(group.getId());
        try
        {
            Path filePath = fileService.storeFile(relativeGroupFolderPath, picture);
            group.setProfilePictureUri(new URI(filePath.toString()));
        }
        catch(Exception e)
        {
            throw new FileStorageException(e.getMessage());
        }
        return groupRepository.save(group);
    }

    //entity getters protected with ACL:

    @PreAuthorize("hasPermission(#group, 'READ') or hasPermission(#group, 'ADMINISTRATION')")
    public Collection<GroupJoinRequest> findGroupJoinRequestsWithAcl(Group group)
    {
        return group.getOpenJoinRequests();
    }

    @PreAuthorize("hasPermission(#group, 'READ') or hasPermission(#group, 'ADMINISTRATION') or #group.privacyPolicy == T(com.desmond.mapeventsapp.persistence.entity.Group.PrivacyPolicies).PUBLIC")
    public Collection<GroupUser> findAllGroupMembersWithAcl(Group group) throws EntityNotFoundException, AccessDeniedException
    {
        return group.getMembers();
    }

    @PreAuthorize("hasPermission(#group, 'READ') or hasPermission(#group, 'ADMINISTRATION') or #group.privacyPolicy == T(com.desmond.mapeventsapp.persistence.entity.Group.PrivacyPolicies).PUBLIC")
    public MessageBoard findGroupMessageBoardWithAcl(Group group)
    {
        return group.getMessageBoardManager().getMessageBoard();
    }

    @PreAuthorize("hasPermission(#group, 'READ') or hasPermission(#group, 'ADMINISTRATION') or #group.privacyPolicy == T(com.desmond.mapeventsapp.persistence.entity.Group.PrivacyPolicies).PUBLIC")
    public User findGroupOwnerWithAcl(Group group)
    {
        return group.getOwner();
    }

    @PreAuthorize("hasPermission(#group, 'READ') or hasPermission(#group, 'ADMINISTRATION') or #group.privacyPolicy == T(com.desmond.mapeventsapp.persistence.entity.Group.PrivacyPolicies).PUBLIC")
    public GroupResource createGroupResourceWithAcl(@NotNull Group group, @Nullable User sessionUser) throws AccessDeniedException
    {
        //need to pass in requesting user:
        GroupResource groupResource = GroupResource.createGroupResourceSecured(group, sessionUser);
        return groupResource;
    }

    private void addGroupMember(Group group, User user)
    {
        GroupUser groupUser = new GroupUser(group, user, GroupUser.MembershipLevels.MEMBER);
        group.addMember(groupUser);
        groupRepository.save(group);
        changeMembershipLevel(GroupUser.MembershipLevels.MEMBER, group, user);
    }
}
