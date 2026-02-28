package com.desmond.mapeventsapp.service.exception;

/*
 * This exception is the be thrown when a username from a valid JWT does not match any users in the db
 */
public class UserDoesNotExistException extends Exception
{
    public UserDoesNotExistException(String message)
    {
        super(message);
    }
}
