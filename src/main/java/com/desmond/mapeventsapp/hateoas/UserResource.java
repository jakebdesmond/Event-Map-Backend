package com.desmond.mapeventsapp.hateoas;

import com.desmond.mapeventsapp.controller.NotificationController;
import com.desmond.mapeventsapp.controller.UserController;
import com.desmond.mapeventsapp.persistence.entity.User;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.hateoas.mvc.ControllerLinkBuilder.linkTo;

@EqualsAndHashCode(of={"user"}, callSuper = false)
@ToString
@Getter
public class UserResource extends EventOwnerResource
{
    private User user;

    public UserResource(@NotNull User user)
    {
        super(user);
        this.user = user;
        final String username = user.getUsername();
        add(linkTo(UserController.class).slash(username).slash("events").slash("attending").withRel("events_attending"));
        add(linkTo(UserController.class).slash(username).slash("groups").withRel("groups"));
        add(linkTo(NotificationController.class).slash(username).withRel("notifications"));
    }

    public static Iterable<UserResource> toUserResourceList(Iterable<User> users)
    {
        List<UserResource> userResources = new ArrayList<>();
        for(User user : users)
        {
            userResources.add(new UserResource(user));
        }
        return userResources;
    }
}
