package com.desmond.mapeventsapp.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class UsernameExistsException extends Exception
{
    public UsernameExistsException(String message)
    {
        super(message);
    }
}
