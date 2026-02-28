package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.AuthenticationService;
import com.desmond.mapeventsapp.service.UserService;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotBlank;
import java.security.Principal;
import java.util.Map;

/*
    There has to be a better way to do this than use a real controller
 */
@RestController
@Validated
@RequestMapping(path = "/test")
public class TestController
{
    @Autowired
    UserService userService;

    @GetMapping()
    public String testEndpoint()
    {
        return "Success";
    }

    @GetMapping("/unauthenticated")
    public String testEndpointUnauthenticated()
    {
        User sessionUser = userService.findSessionUser();
        return "Success Unauthenticated";
    }

    @GetMapping("/authenticated")
    public String testEndpointAuthenticated()
    {
        User sessionUser = userService.findSessionUser();
        return "Success Authenticated";
    }
}
