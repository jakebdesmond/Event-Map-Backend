package com.desmond.mapeventsapp.filter;

import com.desmond.mapeventsapp.persistence.entity.UserCredentials;
import com.desmond.mapeventsapp.service.AuthenticationService;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/*
 * this filter is used to intercept requests sent to the login endpoint
 * this filter will attempt to authenticate the user
 * if authentication is successful, the filter will create a JWT for the user and attach it to the request
 */
@Slf4j
public class LoginProcessingFilter extends AbstractAuthenticationProcessingFilter
{
    public LoginProcessingFilter(AuthenticationManager authenticationManager, String url)
    {
        super(new AntPathRequestMatcher(url));
        setAuthenticationManager(authenticationManager);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest req, HttpServletResponse res) throws AuthenticationException, IOException, ServletException
    {
        UserCredentials userCredentials = new ObjectMapper().readValue(req.getInputStream(), UserCredentials.class);
        return getAuthenticationManager().authenticate(new UsernamePasswordAuthenticationToken(
                userCredentials.getUsername(),
                userCredentials.getPassword(),
                Collections.emptyList()
        ));
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest req, HttpServletResponse res, FilterChain filterChain, Authentication auth) throws IOException, ServletException
    {
        //add the token to the request:
        log.debug(String.format("User %s has been logged in successfully.", ((UserDetails)auth.getPrincipal()).getUsername()));
        AuthenticationService.addToken(res, auth.getName());
    }
}
