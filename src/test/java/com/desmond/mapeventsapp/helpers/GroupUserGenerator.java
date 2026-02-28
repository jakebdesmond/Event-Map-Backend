package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupUser;
import com.desmond.mapeventsapp.persistence.entity.User;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class GroupUserGenerator
{
    public static List<GroupUser> generateGroupUsersForUser(User user, Iterable<Group> groups)
    {
        List<GroupUser> groupUserList = new ArrayList<>();
        for(Group group : groups)
        {
            GroupUser groupUser = new GroupUser(group, user, GroupUser.MembershipLevels.MEMBER);
            groupUserList.add(groupUser);
        }
        return groupUserList;
    }

    public static List<GroupUser> generateGroupUsers(User user, Group group)
    {
        List<User> users = new LinkedList<>();
        users.add(user);
        return generateGroupUsers(users, group);
    }

    public static List<GroupUser> generateGroupUsers(Iterable<User> users, Group group)
    {
        List<GroupUser> groupUserList = new ArrayList<>();
        for(User user : users)
        {
            GroupUser groupUser = new GroupUser(group, user, GroupUser.MembershipLevels.MEMBER);
            groupUserList.add(groupUser);
        }
        return groupUserList;
    }
}
