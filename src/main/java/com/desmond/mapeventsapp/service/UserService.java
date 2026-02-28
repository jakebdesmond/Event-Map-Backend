package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.persistence.dto.UserDto;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.exception.EmailExistsException;
import com.desmond.mapeventsapp.service.exception.FileStorageException;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import com.desmond.mapeventsapp.service.exception.UsernameExistsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityNotFoundException;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.nio.file.Path;
import java.security.Principal;

/*
 * this service is used to register new users
 */
@Service
public class UserService
{
    @Autowired
    UserRepository userRepository;

    @Autowired
    FileService fileService;

    @Autowired
    private PermissionService permissionService;

    //this gets created by the AuthenticationManagerBuilder that is configured in SecurityConfig
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    //assume UserDto has been validated:
    public User saveUser(UserDto userDto) throws UsernameExistsException, EmailExistsException
    {
        //validation that requires db access:
        if(usernameExists(userDto.getUsername()))
        {
            throw new UsernameExistsException(String.format("The username of %s already exists.", userDto.getUsername()));
        }
        if(emailExists(userDto.getEmail()))
        {
            throw new EmailExistsException(String.format("The email address of %s already exists.", userDto.getEmail()));
        }

        User user = new User(userDto);
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        //add user to their own acl as admin
        permissionService.addPermissionForUser(user, BasePermission.ADMINISTRATION, user.getUsername());

        return user;
    }

    public User findUserByUsername(String username)
    {
        return userRepository.findByUsername(username);
    }

    /**
     * Retrieves authentication object from Spring context and attempts to match it to an application User.
     * If Spring authentication is anonymous, the application User returned is null.
     * @return
     */
    public User findSessionUser()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(!(authentication instanceof AnonymousAuthenticationToken))
        {
            String sessionUsername = authentication.getName();
            return userRepository.findByUsername(sessionUsername);
        }
        return null;
    }

    /**
     * Attempts to retrieve an application User using a Spring principal. Returns null if principal is null. if principal not null and no user found -> Exception
     * @param principal
     * @return
     * @throws UserDoesNotExistException
     */
    public User findUserFromPrincipal(Principal principal) throws UserDoesNotExistException
    {
        User user = principal != null && principal.getName() != null ? userRepository.findByUsername(principal.getName()) : null;
        return user;
    }

    //call this when searching for a user as an entity and it cannot be null
    public User findUserEntity(String username) throws EntityNotFoundException
    {
        User user = userRepository.findByUsername(username);
        if(user == null)
        {
            throw new EntityNotFoundException(String.format("User with username %s was not found.", username));
        }
        return user;
    }

    @PreAuthorize("isAuthenticated()")
    public User saveProfilePicture(@NotNull User user, @NotNull MultipartFile picture) throws FileStorageException
    {
        if(user == null || picture == null)
        {
            return null;
        }

        Path relativeUserFolderPath = FileService.createFolderPathForUser(user.getUsername());
        try
        {
            Path filePath = fileService.storeFile(relativeUserFolderPath, picture);
            user.setProfilePictureUri(new URI(filePath.toString()));
        }
        catch(Exception e)
        {
            throw new FileStorageException(e.getMessage());
        }
        return userRepository.save(user);
    }

    private boolean usernameExists(String username)
    {
        return userRepository.findByUsername(username) != null;
    }

    private boolean emailExists(String email)
    {
        return userRepository.findByEmail(email) != null;
    }
}
