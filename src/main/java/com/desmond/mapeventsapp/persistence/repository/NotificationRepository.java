package com.desmond.mapeventsapp.persistence.repository;

import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Collection;

public interface NotificationRepository extends CrudRepository<Notification, Long>
{
    Collection<Notification> findByUser(User user);
}
