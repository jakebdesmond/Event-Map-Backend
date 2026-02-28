package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

/*
 * this service is used to get UserDetails
 * UserDetails: native spring class used to store user info
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService
{
    @Autowired
    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
    {
        //what if the user does not exist?
        User user = userRepository.findByUsername(username);
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(username, user.getPassword(), true, true, true,
                true, AuthorityUtils.createAuthorityList(user.getRole()));
        return userDetails;
    }

}
