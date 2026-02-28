package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.messageboard.GroupMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.IMessageBoardOwner;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.util.FrontendUrlMapper;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.springframework.lang.Nullable;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;

@Entity
@Data
@EqualsAndHashCode(of={"groupName"}, callSuper = true)
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = Group.TABLE_NAME)
public class Group extends EventOwner implements IMessageBoardOwner
{
    public static final String TABLE_NAME = "GROUPS";

    public Group(GroupDto groupDto, User owner)
    {
        super(groupDto.getGroupName());
        this.groupName = groupDto.getGroupName();
        this.description = groupDto.getDescription();
        this.owner = owner;
        setPrivacyPolicy(PrivacyPolicies.valueOf(groupDto.getPrivacyPolicy()));
    }

    /* Policy Descriptions:
     * Public: Any User can view all content and join
     * Private: Users who do not belong can only see: name, description, photo. Invite-only
     */
    public enum PrivacyPolicies
    {
        PRIVATE,
        PUBLIC
    }

    @Column(nullable = false, unique = true)
    private String groupName;

    @Column(nullable = false)
    private String description;

    private URI profilePictureUri;

    @Column(nullable = false)
    private PrivacyPolicies privacyPolicy;

    //this is unidirectional because the owner must belong to the group and so a list of groups a user owns can be found by querying the groups they belong to
    @ManyToOne()
    @JoinColumn(nullable = false)
    @JsonIgnore
    @ToString.Exclude
    private User owner;

    @OneToMany(mappedBy = "id.group", cascade=CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @ToString.Exclude
    private Collection<GroupUser> members = new ArrayList<>();

    @OneToMany(mappedBy = "group", cascade=CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    @ToString.Exclude
    private Collection<GroupJoinRequest> openJoinRequests = new ArrayList<>();

    @OneToOne(cascade = {CascadeType.ALL})
    @JoinColumn(name = "messageBoardManagerId", referencedColumnName = "id")
    @JsonIgnore
    @ToString.Exclude
    private GroupMessageBoardManager messageBoardManager;

    @Override
    public String messageBoardUrl()
    {
        return FrontendUrlMapper.groupMessageBoardUrl(this);
    }

    @Override
    public String ownerName()
    {
        return groupName;
    }

    public void setPrivacyPolicy(PrivacyPolicies privacyPolicy)
    {
        this.privacyPolicy = privacyPolicy;
        syncPrivacyWithMessageBoard();
    }

    public void syncPrivacyWithMessageBoard()
    {
        if(messageBoardManager != null && messageBoardManager.getMessageBoard() != null)
        {
            messageBoardManager.getMessageBoard().setPrivacyPolicy(this.privacyPolicy == PrivacyPolicies.PUBLIC ? MessageBoard.PrivacyPolicies.PUBLIC : MessageBoard.PrivacyPolicies.PRIVATE);
        }
    }

    //Creates an unsecured Group view with fields that can be viewed by anyone; this currently doesn't do anything but is a good concept
    public Group createUnsecuredView()
    {
        Group unsecuredView = new Group();
        unsecuredView.setId(id);
        unsecuredView.setGroupName(groupName);
        unsecuredView.setDescription(description);
        unsecuredView.setProfilePictureUri(profilePictureUri);
        unsecuredView.setPrivacyPolicy(privacyPolicy);
        return unsecuredView;
    }

    public boolean userCanLeave(User user)
    {
        return user != null && !owner.equals(user);
    }

    public boolean userCanJoin(@Nullable User user)
    {
        if(user == null)
        {
            return false;
        }
        for(GroupUser groupUser : members)
        {
            if(groupUser.getId().getUser().equals(user))
                return false;
        }
        return true;
    }

    public boolean userCanApproveMembershipRequests(@Nullable User user)
    {
        return user != null && owner.equals(user);
    }

    public boolean userCanCreateEventForGroup(@Nullable User user)
    {
        return user != null && containsMember(user);
    }

    public void addMember(GroupUser groupUser)
    {
        if(members == null)
        {
            members = new ArrayList<>();
        }
        members.add(groupUser);
    }

    public boolean containsMemberWithId(long id)
    {
        for(GroupUser groupUser : members)
        {
            User member = groupUser.getId().getUser();
            if(member != null && member.getId() == id)
            {
                return true;
            }
        }
        return false;
    }

    public boolean containsMember(User user)
    {
        for(GroupUser groupUser : members)
        {
            User member = groupUser.getId().getUser();
            if(member != null && member.equals(user))
            {
                return true;
            }
        }
        return false;
    }

    public boolean removeMember(GroupUser groupUserToRemove)
    {
        if(members.contains(groupUserToRemove))
        {
            return members.remove(groupUserToRemove);
        }
        return false;
    }
}
