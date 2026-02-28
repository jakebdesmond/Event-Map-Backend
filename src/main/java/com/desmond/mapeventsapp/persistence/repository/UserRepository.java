package com.desmond.mapeventsapp.persistence.repository;

import com.desmond.mapeventsapp.persistence.entity.User;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<User, Long>
{
    User findByUsername(String username);
    User findByEmail(String email);
}
