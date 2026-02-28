package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.persistence.dto.NotificationDto;
import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.NotificationService;
import com.desmond.mapeventsapp.service.UserService;
import com.desmond.mapeventsapp.validation.StringIsNotValue;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Resources;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

@RequestMapping("/notifications")
@Validated
@RestController
public class NotificationController
{
    @Autowired
    UserService userService;

    @Autowired
    NotificationService notificationService;

    @GetMapping("/{username}")
    public Resources<Notification> findUserNotifications(@PathVariable @NotBlank @StringIsNotValue(invalidValue = "null") String username) throws EntityNotFoundException
    {
        User user = userService.findUserByUsername(username);
        Iterable<Notification> notifications = notificationService.findUserNotifications(user);
        return notificationService.createNotificationResourcesWithAcl(notifications);
    }

    @PatchMapping("/{notificationId}")
    public Notification patchNotification(@RequestBody @Valid NotificationDto dto, @PathVariable Long notificationId) throws EntityNotFoundException
    {
        Notification notification = notificationService.findById(notificationId);
        return notificationService.patchNotification(notification, dto);
    }

    @DeleteMapping("/{notificationId}")
    public void deleteNotification(@PathVariable Long notificationId) throws EntityNotFoundException
    {
        Notification notification = notificationService.findById(notificationId);
        notificationService.deleteNotification(notification);
    }
}
