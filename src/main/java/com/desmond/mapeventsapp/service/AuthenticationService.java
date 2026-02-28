package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.exception.NullJwtException;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.lang.Nullable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestHeader;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

/*
 * this service is used to create JWT tokens and retrieve JWT tokens from http request headers
 * this service is used as a delegation for our authentication filters
 */

//should this be a real service instead of using static methods?
public class AuthenticationService
{
    //10 days seems like a lot
    private static final long EXPIRATION_TIME = 86400000; //10 days
    private static final String SIGNING_KEY = "SecretKey";
    private static final String PREFIX = "Bearer";
    public static final String AUTHORIZATION_HEADER = "authorization";

    public static void addToken(HttpServletResponse response, String username)
    {
        String jwtToken = createToken(username);
        response.addHeader(AUTHORIZATION_HEADER, PREFIX + jwtToken);
        //allows for exposure of Authorization header at the JavaScript front-end
        response.addHeader("Access-Control-Expose-Headers", "Authorization");
    }

    //for testing purposes
    public static String createToken(String username, Date expiration)
    {
        String jwtToken = Jwts.builder().setSubject(username)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS512, SIGNING_KEY).compact();
        return jwtToken;
    }

    public static String createToken(String username)
    {
        Date expiration = new Date(System.currentTimeMillis() + EXPIRATION_TIME);
        return createToken(username, expiration);
    }

    private static void validateTokenNullable(@Nullable String jwt)
    {
        if(jwt != null)
        {
            if(jwt.equals(""))
            {
                throw new JwtException("Jwt cannot be blank.");
            }
            if(jwt.equals("null"))
            {
                throw new NullJwtException("JWT cannot be null");
            }
        }
    }

    private static void validateTokenNotNull(@NotNull String jwt)
    {
        if(jwt == null)
        {
            throw new NullJwtException("JWT cannot be null");
        }
        validateTokenNullable(jwt);
    }

    public static Authentication getAuthentication(HttpServletRequest request)
    {
        String jwt = request.getHeader(AUTHORIZATION_HEADER);
        validateTokenNullable(jwt);
        //jwt can be null
        String user = jwt != null ? getUsernameFromJwt(jwt) : null;
        if(user != null)
        {
            return new UsernamePasswordAuthenticationToken(user, null, Collections.emptyList());
        }
        return null;
    }

    public static User findUserFromJwt(@NotNull UserService userService, @RequestHeader Map<String, String> headers) throws UserDoesNotExistException
    {
        String sessionUsername = AuthenticationService.findUsernameFromHeadersIfJwtOrElseNull(headers);
        //if sessionUsername != null, then sessionUser cannot be null
        User sessionUser = sessionUsername != null ? userService.findUserByUsername(sessionUsername) : null;
        if(sessionUser == null)
        {
            // Jwt is from a user that has been deleted
            throw new UserDoesNotExistException(String.format("User with username %s does not exist.", sessionUsername));
        }
        return sessionUser;
    }

    public static String findUsernameFromHeadersIfJwtOrElseNull(@NotNull Map<String, String> headers) throws JwtException
    {
        String jwt = headers.containsKey(AUTHORIZATION_HEADER.toLowerCase()) ? headers.get(AuthenticationService.AUTHORIZATION_HEADER.toLowerCase()) : null;
        //if the headers contain the authorization header, the jwt cannot be null
        if(headers.containsKey(AUTHORIZATION_HEADER.toLowerCase()))
        {
            validateTokenNotNull(jwt);
        }
        else
        {
            validateTokenNullable(jwt);
        }
        String username = (jwt != null) ? getUsernameFromJwt(jwt) : null;
        return username;
    }

    public static String findUsernameFromHeadersIfJwtOrElseException(@NotNull Map<String, String> headers) throws JwtException
    {
        String jwt = headers.containsKey(AUTHORIZATION_HEADER.toLowerCase()) ? headers.get(AuthenticationService.AUTHORIZATION_HEADER.toLowerCase()) : null;
        //if the headers contain the authorization header, the jwt cannot be null
        if(headers.containsKey(AUTHORIZATION_HEADER.toLowerCase()))
        {
            validateTokenNotNull(jwt);
        }
        String username = getUsernameFromJwt(jwt);
        return username;
    }

    //In what cases do I need to validate JWTs instead of letting Spring security do it?
    public static String getUsernameFromJwt(@NotNull String jwt) throws JwtException
    {
        validateTokenNotNull(jwt);
        String username = Jwts.parser()
                .setSigningKey(SIGNING_KEY)
                .parseClaimsJws(jwt.replace(PREFIX, ""))
                .getBody()
                .getSubject();
        return username;
    }

    //return whatever is in authorization header. can return null jwt.
    public static String getJwtFromHeaders(Map<String, String> headers)
    {
        String jwt = null;
        if(headers.containsKey(AUTHORIZATION_HEADER))
        {
            jwt = headers.get(AUTHORIZATION_HEADER);
        }
        else if(headers.containsKey(AUTHORIZATION_HEADER.toLowerCase()))
        {
            jwt = headers.get(AUTHORIZATION_HEADER.toLowerCase());
        }
        return jwt;
    }
}
