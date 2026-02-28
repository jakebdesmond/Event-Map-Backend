package com.desmond.mapeventsapp.filter;

import com.desmond.mapeventsapp.service.AuthenticationService;
import io.jsonwebtoken.JwtException;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/*
 * this filter is used to intercept all requests sent to endpoints that require authentication
 * this filter will enforce that the request has a valid JWT token
 * in the future, I would like to consider implementing this similar to this example: https://svlada.com/jwt-token-authentication-with-spring-boot/#jwt-authentication
 */
@NoArgsConstructor
public class JwtTokenAuthenticationProcessingFilter extends GenericFilterBean
{
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException, JwtException
    {
        Authentication authentication;
        try
        {
            authentication = AuthenticationService.getAuthentication((HttpServletRequest)request);
        }
        catch(JwtException e)
        {
            //modify the response to include our error message
            HttpServletResponse httpResponse = (HttpServletResponse)response;
            httpResponse.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }

        SecurityContextHolder.getContext().
                setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }
}
