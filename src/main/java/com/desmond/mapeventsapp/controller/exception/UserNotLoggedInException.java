package com.desmond.mapeventsapp.controller.exception;

import org.springframework.security.core.AuthenticationException;

public class UserNotLoggedInException extends AuthenticationException
{
    public UserNotLoggedInException(String msg, Throwable t)
    {
        super(msg, t);
    }

    public UserNotLoggedInException(String msg)
    {
        super(msg);
    }
}
