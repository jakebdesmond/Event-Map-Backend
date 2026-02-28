package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import javax.persistence.EntityNotFoundException;
import javax.validation.ConstraintViolationException;
import java.io.FileNotFoundException;

@ControllerAdvice
public class GlobalControllerExceptionHandler
{
    @ResponseStatus(value = HttpStatus.UNAUTHORIZED, reason = "Requesting User does not exist.")
    @ExceptionHandler(UserDoesNotExistException.class)
    public void handleUserNotFoundException() {}

    @ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Requested entity could not be found.")
    @ExceptionHandler(EntityNotFoundException.class)
    public void handleEntityNotFoundException() {}

    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR, reason = "An error occurred while trying to save the file.")
    @ExceptionHandler(FileStorageException.class)
    public void handleFileStorageException() {}

    @ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "File not found")
    @ExceptionHandler(FileNotFoundException.class)
    public void handleFileNotFoundException() {}

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED, reason = "Bad JWT.")
    @ExceptionHandler(JwtException.class)
    public void handleJwtException() {}

    @ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "Failed in validating part of the request.")
    @ExceptionHandler(ConstraintViolationException.class)
    public void handleContraintViolationException() {}

    @ResponseStatus(value = HttpStatus.FORBIDDEN, reason = "User lacks the required authorization to access the requested resource or perform the requested action.")
    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDeniedException() {}

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED, reason = "User lacks sufficient authentication to access the requested resource or perform the requested action.")
    @ExceptionHandler(AuthenticationException.class)
    public void handleAuthenticationException() {}
}
