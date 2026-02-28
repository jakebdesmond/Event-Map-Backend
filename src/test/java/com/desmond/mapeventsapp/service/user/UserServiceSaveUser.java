package com.desmond.mapeventsapp.service.user;

import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.UserDto;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.exception.EmailExistsException;
import com.desmond.mapeventsapp.service.exception.UsernameExistsException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;

public class UserServiceSaveUser extends UserServiceBase
{
    //US.SU.1
    @Test
    public void saveUser() throws UsernameExistsException, EmailExistsException
    {
        UserDto dto = UserGenerator.generateUserDto();
        User expectedUser = new User(dto);
        Mockito.when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        User actualUser = userService.saveUser(dto);
        assertEquals(expectedUser, actualUser);
    }

    //US.SU.2
    @Test(expected = EmailExistsException.class)
    public void saveUserEmailExists() throws UsernameExistsException, EmailExistsException
    {
        UserDto dto = UserGenerator.generateUserDto();
        User expectedUser = new User(dto);
        Mockito.when(userRepository.findByEmail(dto.getEmail())).thenReturn(expectedUser);
        Mockito.when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        userService.saveUser(dto);
    }

    //US.SU.3
    @Test(expected = UsernameExistsException.class)
    public void saveUserUsernameExists() throws UsernameExistsException, EmailExistsException
    {
        UserDto dto = UserGenerator.generateUserDto();
        User expectedUser = new User(dto);
        Mockito.when(userRepository.findByUsername(dto.getUsername())).thenReturn(expectedUser);
        Mockito.when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        userService.saveUser(dto);
    }
}
