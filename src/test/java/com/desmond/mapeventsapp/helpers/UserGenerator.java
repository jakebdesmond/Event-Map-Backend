package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.persistence.dto.UserDto;
import org.apache.commons.lang3.RandomStringUtils;

import com.desmond.mapeventsapp.persistence.entity.User;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.LinkedList;
import java.util.List;

public class UserGenerator
{
    private static String randomEmail()
    {
        return String.format("%s@%s.com", RandomStringUtils.randomAlphabetic(10), RandomStringUtils.randomAlphabetic(3));
    }

    public static UserDto generateUserDto(String username, String password)
    {
        String matchingPassword = password;
        String email = randomEmail();
        String role = RandomStringUtils.randomAlphabetic(10);
        String description = RandomStringUtils.randomAlphabetic(10);
        String displayName = username;
        UserDto dto = new UserDto(username, password, matchingPassword, email, role, description, displayName);
        return dto;
    }

    public static User generateValidUser(String username, String password, String email, String role)
    {
        return User.builder().username(username).password(password).email(email).role(role).build();
    }

    public static UserDto generateUserDto(String username)
    {
        String password = RandomStringUtils.randomAlphabetic(10);
        return generateUserDto(username, password);
    }

    public static UserDto generateUserDto()
    {
        String username = RandomStringUtils.randomAlphabetic(10);
        String password = RandomStringUtils.randomAlphabetic(10);
        return generateUserDto(username, password);
    }

    public static List<User> generateListOfUsers(int count)
    {
        List<User> userList = new LinkedList<>();
        for(int i = 0; i < count; i++)
        {
            userList.add(new User(generateUserDto()));
            userList.get(i).setId((new Long(i)));
        }
        return userList;
    }
}
