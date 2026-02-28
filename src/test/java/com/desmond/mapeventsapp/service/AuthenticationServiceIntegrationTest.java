package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.UserDto;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.Assert.*;

//these tests require the entire spring context to bootstrap
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("integration-testing")
//tell spring that each method in the class will dirty the context, which will require the context to be recreated
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class AuthenticationServiceIntegrationTest
{
    @Autowired
    private WebApplicationContext context;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mvc;

    @Before
    public void setup()
    {
        mvc = MockMvcBuilders
                .webAppContextSetup(context)
                .addFilter(springSecurityFilterChain)
                .build();

        try
        {
            UserDto dto = UserGenerator.generateUserDto(AuthenticationServiceTest.TEST_USERNAME, AuthenticationServiceTest.TEST_PASSWORD);
            User user = new User(dto);
            user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
            userRepository.save(user);
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    @Test
    public void shouldNotAllowAccessToUnauthenticatedUsers() throws Exception
    {
        mvc.perform(MockMvcRequestBuilders.get("/test")).andExpect(status().isUnauthorized());
    }

    @Test
    public void existentUserCanGetTokenAndAuth() throws Exception
    {
        String body = "{\"username\":\"" + AuthenticationServiceTest.TEST_USERNAME + "\", \"password\":\""
                + AuthenticationServiceTest.TEST_PASSWORD + "\"}";

        MvcResult result = mvc.perform(MockMvcRequestBuilders.post("/login")
                .content(body))
                .andExpect(status().isOk()).andReturn();

        String jwt = result.getResponse().getHeader(AuthenticationService.AUTHORIZATION_HEADER);
        mvc.perform(MockMvcRequestBuilders.get("/test").header(AuthenticationService.AUTHORIZATION_HEADER, jwt)).andExpect(status().isOk());
    }

    @Test
    public void nonExistentUserCannotGetToken() throws Exception
    {
        String nonExistentUsername = "nonexistent";
        String body = "{\"username\":\"" + nonExistentUsername + "\", \"password\":\""
                + AuthenticationServiceTest.TEST_PASSWORD + "\"}";
        mvc.perform(MockMvcRequestBuilders.post("/login")
                .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testGetUsernameFromJwtMatches() throws Exception
    {
        String body = "{\"username\":\"" + AuthenticationServiceTest.TEST_USERNAME + "\", \"password\":\""
                + AuthenticationServiceTest.TEST_PASSWORD + "\"}";
        MvcResult result = mvc.perform(MockMvcRequestBuilders.post("/login")
                .content(body))
                .andReturn();

        String jwt = result.getResponse().getHeader(AuthenticationService.AUTHORIZATION_HEADER);
        String username = AuthenticationService.getUsernameFromJwt(jwt);
        assertTrue(username.equals(AuthenticationServiceTest.TEST_USERNAME));
    }
}
