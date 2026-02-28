package com.desmond.mapeventsapp.persistence.entity;

import com.desmond.mapeventsapp.persistence.entity.embedded.GroupUserKey;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Entity
@EqualsAndHashCode
@ToString
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupUser
{
    public enum MembershipLevels
    {
        NONE,
        OWNER,
        ADMIN,
        MEMBER
    }

    public GroupUser(Group group, User user, MembershipLevels membershipLevel)
    {
        this.id = new GroupUserKey(group, user);
        this.membershipLevel = membershipLevel;
    }

    @EmbeddedId
    private GroupUserKey id;

    private MembershipLevels membershipLevel;

    public static Iterable<User> toUserList(@NotNull Iterable<GroupUser> groupUsers)
    {
        List<User> userList = new ArrayList<>();
        for(GroupUser groupUser : groupUsers)
        {
            userList.add(groupUser.getId().getUser());
        }
        return userList;
    }

    public static Iterable<Group> toGroupList(@NotNull Iterable<GroupUser> groupUsers)
    {
        List<Group> groupList = new ArrayList<>();
        for(GroupUser groupUser : groupUsers)
        {
            groupList.add(groupUser.getId().getGroup());
        }
        return groupList;
    }
}
