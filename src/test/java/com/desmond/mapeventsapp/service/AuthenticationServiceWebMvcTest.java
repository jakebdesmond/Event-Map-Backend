package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.controller.ControllerTestBase;
import com.desmond.mapeventsapp.controller.TestController;
import com.desmond.mapeventsapp.helpers.MockMVCHelper;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.persistence.repository.GroupRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.JwtException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TestController.class)
public class AuthenticationServiceWebMvcTest extends ControllerTestBase
{
    private static String TEST_USER = "testUser123";
    private static String UNAUTHENTICATED_URI = "/test/unauthenticated";
    private static String AUTHENTICATED_URI = "/test/authenticated";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    private void testBase(String jwt, String uri, boolean sessionUserExists, int eStatus) throws Exception
    {
        String username;
        try
        {
            username = AuthenticationService.getUsernameFromJwt(jwt);
        }
        catch(JwtException e)
        {
            username = null;
        }
        User user = username != null ? new User(UserGenerator.generateUserDto(username)) : new User(UserGenerator.generateUserDto());
        if(sessionUserExists)
        {
            if(username != null)
            {
                Mockito.when(userService.findSessionUser()).thenReturn(user);
            }
        }
        else
        {
            Mockito.when(userService.findSessionUser()).thenThrow(UserDoesNotExistException.class);
        }

        mockMvc.perform(get(uri).headers(MockMVCHelper.buildHeaders(jwt)))
                .andExpect(status().is(eStatus));
    }

    //AS.UE.1
    @Test
    public void unauthenticatedEndpoint() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        String uri = "/test/unauthenticated";
        boolean sessionUserExists = true;
        int eStatus = 200;
        testBase(jwt, UNAUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.UE.2
    // todo: review "Better Backend Testing" task
    /*@Test
    public void unauthenticatedEndpointUserDoesNotExist() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean sessionUserExists = false;
        int eStatus = 401;
        testBase(jwt, UNAUTHENTICATED_URI, sessionUserExists, eStatus);
    }*/

    //AS.UE.3
    @Test
    public void unauthenticatedEndpointJwtExpired() throws Exception
    {
        String jwt = MockMVCHelper.expiredJwt(TEST_USER);
        boolean sessionUserExists = true;
        int eStatus = 401;
        testBase(jwt, UNAUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.UE.4
    @Test
    public void unauthenticatedEndpointJwtNull() throws Exception
    {
        String jwt = null;
        boolean sessionUserExists = true;
        int eStatus = 200;
        testBase(jwt, UNAUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.UE.5
    @Test
    public void unauthenticatedEndpointJwtEmpty() throws Exception
    {
        String jwt = "";
        boolean sessionUserExists = true;
        int eStatus = 401;
        testBase(jwt, UNAUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.UE.6
    @Test
    public void unauthenticatedEndpointJwtInvalid() throws Exception
    {
        String jwt = "invalidJwt123";
        boolean sessionUserExists = true;
        int eStatus = 401;
        testBase(jwt, UNAUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.AE.1
    @Test
    public void authenticatedEndpoint() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean sessionUserExists = true;
        int eStatus = 200;
        testBase(jwt, AUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.AE.2
    // todo: review "Better Backend Testing" task
    /*@Test
    public void authenticatedEndpointUserDoesNotExist() throws Exception
    {
        String jwt = MockMVCHelper.nonExpiredJwt(TEST_USER);
        boolean sessionUserExists = false;
        int eStatus = 401;
        testBase(jwt, AUTHENTICATED_URI, sessionUserExists, eStatus);
    }*/

    //AS.AE.3
    @Test
    public void authenticatedEndpointJwtExpired() throws Exception
    {
        String jwt = MockMVCHelper.expiredJwt(TEST_USER);
        boolean sessionUserExists = true;
        int eStatus = 401;
        testBase(jwt, AUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.AE.4
    @Test
    public void authenticatedEndpointJwtNull() throws Exception
    {
        String jwt = null;
        boolean sessionUserExists = true;
        int eStatus = 401;
        testBase(jwt, AUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.AE.5
    @Test
    public void authenticatedEndpointJwtEmpty() throws Exception
    {
        String jwt = "";
        boolean sessionUserExists = true;
        int eStatus = 401;
        testBase(jwt, AUTHENTICATED_URI, sessionUserExists, eStatus);
    }

    //AS.AE.6
    @Test
    public void authenticatedEndpointJwtInvalid() throws Exception
    {
        String jwt = "invalidJwt123";
        boolean sessionUserExists = true;
        int eStatus = 401;
        testBase(jwt, AUTHENTICATED_URI, sessionUserExists, eStatus);
    }
}
