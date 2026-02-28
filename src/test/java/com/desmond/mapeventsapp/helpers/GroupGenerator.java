package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.Group;
import com.desmond.mapeventsapp.persistence.entity.GroupUser;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class GroupGenerator
{
    public static Group generateValidGroup(User owner, String groupName, String description, Group.PrivacyPolicies privacyPolicy)
    {
        Group group = Group.builder().owner(owner).groupName(groupName).description(description).privacyPolicy(privacyPolicy).build();
        GroupUser groupUser = new GroupUser(group, owner, GroupUser.MembershipLevels.MEMBER);
        List<GroupUser> groupUserList = new LinkedList<>();
        groupUserList.add(groupUser);
        group.setMembers(groupUserList);
        return group;
    }

    public static List<Group> randomGroupList(int count)
    {
        List<Group> groupList = new ArrayList<>();
        for(int i = 0; i < count; i++)
        {
            Group group = new Group();
            group.setId(new Long(i));
            groupList.add(group);
        }
        return groupList;
    }

    private static Group.PrivacyPolicies randomPrivacyPolicy()
    {
        Random random = new Random();
        int pos = random.nextInt(Group.PrivacyPolicies.values().length);
        return Group.PrivacyPolicies.values()[pos];
    }

    public static GroupDto createGroupDto()
    {
        Random random = new Random();
        String groupName = RandomStringUtils.randomAlphabetic(10);
        String groupDescription = RandomStringUtils.randomAlphabetic(10);
        String privacyPolicy = randomPrivacyPolicy().name();
        return new GroupDto(groupName, groupDescription, privacyPolicy);
    }
}
