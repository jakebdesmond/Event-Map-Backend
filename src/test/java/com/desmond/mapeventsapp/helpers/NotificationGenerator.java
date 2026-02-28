package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.persistence.dto.NotificationDto;
import com.desmond.mapeventsapp.persistence.entity.Notification;
import com.desmond.mapeventsapp.persistence.entity.User;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.Date;

public class NotificationGenerator
{
    public static Notification generateNotificationWithoutId(User user)
    {
        String text = RandomStringUtils.randomAlphabetic(10);
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(text);
        notification.setCreateDate(new Date());
        notification.setRead(false);
        return notification;
    }

    //for testing patches
    public static NotificationDto generateDtoFromNotification(Notification notification)
    {
        return new NotificationDto(notification.getId(), notification.getMessage(), notification.isRead());
    }
}
