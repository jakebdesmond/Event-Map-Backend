package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.exception.NullJwtException;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@ActiveProfiles("test")
public class AuthenticationServiceTest
{
    public static final String TEST_USERNAME = "testuser123";
    public static final String NON_MATCHING_USERNAME = "notMatchingUser123";
    public static final String TEST_PASSWORD = "Pass1word";

    //AS.GUFJ.1
    @Test
    public void testGetUsernameFromJwtNoMatches()
    {
        String validNonMatchingJwt = MockMVCHelper.nonExpiredJwt(NON_MATCHING_USERNAME);
        String username = AuthenticationService.getUsernameFromJwt(validNonMatchingJwt);
        assertFalse(username.equals(TEST_USERNAME));
    }

    //AS.GUFJ.2
    @Test(expected = MalformedJwtException.class)
    public void testGetUsernameFromJwtInvalid()
    {
        String validNonMatchingJwt = "asdf1234";
        AuthenticationService.getUsernameFromJwt(validNonMatchingJwt);
    }

    //AS.GUFJ.3
    @Test(expected = NullJwtException.class)
    public void testGetUsernameFromJwtNull()
    {
        String jwt = null;
        AuthenticationService.getUsernameFromJwt(jwt);
    }

    //AS.GUFJ.4
    @Test
    public void testGetJwtFromHeadersNotBlank()
    {
        String jwt = "1234";
        Map<String, String> headers = new HashMap<>();
        headers.put(AuthenticationService.AUTHORIZATION_HEADER, jwt);
        String jwtReturned = AuthenticationService.getJwtFromHeaders(headers);
        assertEquals(jwt, jwtReturned);
    }

    @Test
    public void testGetJwtFromHeadersBlank()
    {
        String jwt = "";
        Map<String, String> headers = new HashMap<>();
        headers.put(AuthenticationService.AUTHORIZATION_HEADER, jwt);
        String jwtReturned = AuthenticationService.getJwtFromHeaders(headers);
        assertEquals("", jwtReturned);
    }

    @Test
    public void testGetJwtFromHeadersNull()
    {
        String jwt = null;
        Map<String, String> headers = new HashMap<>();
        headers.put(AuthenticationService.AUTHORIZATION_HEADER, jwt);
        String jwtReturned = AuthenticationService.getJwtFromHeaders(headers);
        assertEquals(null, jwtReturned);
    }

    public void findUserFromJwtBase(String jwt, boolean jwtExists, boolean userExists, boolean userServiceNotNull, boolean eUserNotNull) throws UserDoesNotExistException
    {
        String username;
        try {
            username = AuthenticationService.getUsernameFromJwt(jwt);
        } catch(JwtException e)
        {
            username = null;
        }
        User user = username != null ? new User(UserGenerator.generateUserDto(username)) : new User(UserGenerator.generateUserDto());
        UserService mockUserService = Mockito.mock(UserService.class);
        if(userExists)
        {
            if(jwtExists)
            {
                Mockito.when(mockUserService.findUserByUsername(username)).thenReturn(user);
            }
        }
        else
        {
            Mockito.when(mockUserService.findUserByUsername(username)).thenThrow(UserDoesNotExistException.class);
        }
        Map<String, String> headers = new HashMap<>();
        if(jwtExists)
        {
            headers.put(AuthenticationService.AUTHORIZATION_HEADER, jwt);
        }
        User sessionUser = AuthenticationService.findUserFromJwt(mockUserService, headers);
        assertEquals(eUserNotNull, sessionUser != null);
    }

    //AS.FUFJ.1
    @Test
    public void findUserFromJwt() throws UserDoesNotExistException
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        boolean jwtExists = true;
        boolean userExists = true;
        boolean userServiceNotNull = true;
        boolean eUserNotNull = true;
        findUserFromJwtBase(jwt, jwtExists, userExists, userServiceNotNull, eUserNotNull);
    }

    //AS.FUFJ.2
    // todo: review "Better Backend Testing" task
    /*@Test(expected = UserDoesNotExistException.class)
    public void findUserFromJwtUserDoesNotExist() throws UserDoesNotExistException
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(username);
        boolean jwtExists = true;
        boolean userExists = false;
        boolean userServiceNotNull = true;
        boolean eUserNotNull = true;
        findUserFromJwtBase(jwt, jwtExists, userExists, userServiceNotNull, eUserNotNull);
    }*/

    //AS.FUFJ.3
    @Test(expected = ExpiredJwtException.class)
    public void findUserFromJwtJwtExpired() throws UserDoesNotExistException
    {
        String username = "testUser123";
        String jwt = MockMVCHelper.expiredJwt(username);
        boolean jwtExists = true;
        boolean userExists = true;
        boolean userServiceNotNull = true;
        boolean eUserNotNull = true;
        findUserFromJwtBase(jwt, jwtExists, userExists, userServiceNotNull, eUserNotNull);
    }

    //AS.FUFJ.4
    @Test(expected = NullJwtException.class)
    public void findUserFromJwtJwtNull() throws UserDoesNotExistException
    {
        String username = "testUser123";
        String jwt = null;
        boolean jwtExists = true;
        boolean userExists = true;
        boolean userServiceNotNull = true;
        boolean eUserNotNull = true;
        findUserFromJwtBase(jwt, jwtExists, userExists, userServiceNotNull, eUserNotNull);
    }

    //AS.FUFJ.5
    @Test(expected = JwtException.class)
    public void findUserFromJwtEmptyJwt() throws UserDoesNotExistException
    {
        String username = "testUser123";
        String jwt = "";
        boolean jwtExists = true;
        boolean userExists = true;
        boolean userServiceNotNull = true;
        boolean eUserNotNull = true;
        findUserFromJwtBase(jwt, jwtExists, userExists, userServiceNotNull, eUserNotNull);
    }

    //AS.FUFJ.6
    @Test(expected = MalformedJwtException.class)
    public void findUserFromJwtInvalidJwt() throws UserDoesNotExistException
    {
        String username = "testUser123";
        String jwt = "invalidJwt";
        boolean jwtExists = true;
        boolean userExists = true;
        boolean userServiceNotNull = true;
        boolean eUserNotNull = true;
        findUserFromJwtBase(jwt, jwtExists, userExists, userServiceNotNull, eUserNotNull);
    }

    //AS.FUFJ.7
    // todo: review "Better Backend Testing" task
    /*@Test
    public void findUserFromJwtJwtDoesNotExist() throws UserDoesNotExistException
    {
        String username = "testUser123";
        String jwt = null;
        boolean jwtExists = false;
        boolean userExists = true;
        boolean userServiceNotNull = true;
        boolean eUserNotNull = false;
        findUserFromJwtBase(jwt, jwtExists, userExists, userServiceNotNull, eUserNotNull);
    }*/

    private void findUsernameFromHeadersIfJwtOrElseNullBase(boolean isValidJwt) throws JwtException
    {
        String eUsername = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(eUsername);
        HttpHeaders headers = MockMVCHelper.buildHeaders(isValidJwt ? jwt : null);
        String aUsername = AuthenticationService.findUsernameFromHeadersIfJwtOrElseNull(headers.toSingleValueMap());
        if(isValidJwt)
        {
            assertEquals(eUsername, aUsername);
        }
        else
        {
            assertNull(aUsername);
        }
    }

    //AS.FUFHIJOEN.1
    @Test
    public void findUsernameFromHeadersIfJwtOrElseNull()
    {
        boolean isValidJwt = true;
        findUsernameFromHeadersIfJwtOrElseNullBase(isValidJwt);
    }

    //AS.FUFHIJOEN.2
    @Test
    public void findUsernameFromHeadersIfJwtOrElseNullJwtIsInvalid()
    {
        boolean isValidJwt = false;
        findUsernameFromHeadersIfJwtOrElseNullBase(isValidJwt);
    }

    private void findUsernameFromHeadersIfJwtOrElseExceptionBase(boolean isValidJwt) throws JwtException
    {
        String eUsername = "testUser123";
        String jwt = MockMVCHelper.nonExpiredJwt(eUsername);
        HttpHeaders headers = MockMVCHelper.buildHeaders(isValidJwt ? jwt : null);
        String aUsername = AuthenticationService.findUsernameFromHeadersIfJwtOrElseException(headers.toSingleValueMap());
        if(isValidJwt)
        {
            assertEquals(eUsername, aUsername);
        }
    }

    //AS.FUFHIJOEE.1
    @Test
    public void findUsernameFromHeadersIfJwtOrElseException()
    {
        boolean isValidJwt = true;
        findUsernameFromHeadersIfJwtOrElseExceptionBase(isValidJwt);
    }

    //AS.FUFHIJOEE.2
    @Test(expected = JwtException.class)
    public void findUsernameFromHeadersIfJwtOrElseExceptionJwtIsInvalid()
    {
        boolean isValidJwt = false;
        findUsernameFromHeadersIfJwtOrElseExceptionBase(isValidJwt);
    }
}
