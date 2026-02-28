package com.desmond.mapeventsapp.service.exception;

import io.jsonwebtoken.JwtException;

public class NullJwtException extends JwtException {
    public NullJwtException(String message)
    {
        super(message);
    }
}
