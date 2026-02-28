package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.service.AuthenticationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;

import java.util.Date;

public class MockMVCHelper
{
    public static HttpHeaders buildHeaders(String jwt)
    {
        HttpHeaders headers = new HttpHeaders();
        if(jwt != null)
        {
            headers.add(AuthenticationService.AUTHORIZATION_HEADER, jwt);
        }
        return headers;
    }

    public static String asJsonString(Object obj) throws JsonProcessingException
    {
        return new ObjectMapper().writeValueAsString(obj);
    }

    public static String expiredJwt(String username)
    {
        Date expiredDate = new Date(new Date().getTime() - 1000);
        return AuthenticationService.createToken(username, expiredDate);
    }

    public static String nonExpiredJwt(String username)
    {
        return AuthenticationService.createToken(username);
    }
}
