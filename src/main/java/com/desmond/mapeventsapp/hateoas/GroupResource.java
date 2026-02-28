package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.controller.GroupController;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupUser;
import com.desmond.mapeventsapp.persistence.entity.User;
import lombok.*;
import org.springframework.lang.Nullable;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.hateoas.mvc.ControllerLinkBuilder.linkTo;

@NoArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class GroupResource extends EventOwnerResource
{
    private Group group;
    private GroupUser.MembershipLevels sessionUserMembershipLevel;
    private int groupMemberCount;

    public GroupResource(@NotNull Group group, @Nullable User sessionUser)
    {
        super(group);
        commonConstruct(group);
        calcAndSetsessionUserMembershipLevel(sessionUser);
    }

    public void commonConstruct(@NotNull Group group)
    {
        this.group = group;
        this.groupMemberCount = group.getMembers().size();
    }

    public static GroupResource createGroupResourceSecured(Group group, @Nullable User sessionUser)
    {
        GroupResource groupResource = new GroupResource(group, sessionUser);
        groupResource.addLinks();
        return groupResource;
    }

    //creates a group view that does not contain sensitive information; should replace with better privacy handling
    public static GroupResource createGroupResourceUnsecured(Group group, @Nullable User sessionUser)
    {
        Group unsecuredGroup = group.createUnsecuredView();
        GroupResource groupResource = new GroupResource(unsecuredGroup, sessionUser);
        //all links should be added as the link text is not sensitive
        groupResource.addLinks();
        return groupResource;
    }

    public void addLinks()
    {
        add(linkTo(GroupController.class).slash(this.group.getId()).slash("owner").withRel("owner"));
        add(linkTo(GroupController.class).slash(this.group.getId()).slash("members").withRel("members"));
        add(linkTo(GroupController.class).slash(this.group.getId()).slash("open_join_requests").withRel("open_join_requests"));
        add(linkTo(GroupController.class).slash(this.group.getId()).slash("messageBoard").withRel("message_board"));
    }

    public void calcAndSetsessionUserMembershipLevel(@Nullable User sessionUser)
    {
        this.sessionUserMembershipLevel = GroupUser.MembershipLevels.NONE;
        //if there is no other better way to do this I need an endpoint for user permission
        if(sessionUser != null)
        {
            for(GroupUser member : group.getMembers())
            {
                if(member.getId().getUser().equals(sessionUser))
                {
                    this.sessionUserMembershipLevel = member.getMembershipLevel();
                    break;
                }
            }
        }
    }

    public static List<GroupResource> toGroupResources(Iterable<Group> groups, User sessionUser)
    {
        List<GroupResource> groupResources = new ArrayList<>();
        for(Group group : groups)
        {
            groupResources.add(new GroupResource(group, sessionUser));
        }
        return groupResources;
    }
}
