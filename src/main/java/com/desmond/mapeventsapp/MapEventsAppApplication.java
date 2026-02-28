package com.desmond.mapeventsapp;

import com.desmond.mapeventsapp.persistence.dto.GroupDto;
import com.desmond.mapeventsapp.persistence.entity.*;
import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.repository.*;

import com.desmond.mapeventsapp.security.PermissionService;
import com.desmond.mapeventsapp.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@SpringBootApplication
public class MapEventsAppApplication {

	@Autowired
	UserRepository userRepository;

	@Autowired
	GroupRepository groupRepository;

	@Autowired
	EventRepository eventRepository;

	@Autowired
    EventMessageBoardManagerRepository eventMessageBoardManagerRepository;

	@Autowired
	private PermissionService permissionService;

	@Autowired
	private GroupService groupService;

	@Bean
	@Profile("local")
	CommandLineRunner commandLineRunner()
	{
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		//really need to be using service methods for this when possible..
		return args -> {
			String adminUsername = "admin";
			String adminPassword = "admin";
			adminPassword = encoder.encode(adminPassword);
			String adminRole = "ADMIN";
			String adminEmail = "admin@admin.com";
			User admin = User.builder().username(adminUsername).password(adminPassword).email(adminEmail).role(adminRole).displayName(adminUsername).build();
			admin.setEoName(adminUsername);
			userRepository.save(admin);
			//need to manually set an authentication object in security context:
			List<SimpleGrantedAuthority> authorities = new ArrayList<>();
			authorities.add(new SimpleGrantedAuthority("ADMIN"));
			Authentication authentication = new UsernamePasswordAuthenticationToken(adminUsername, adminPassword, authorities);
			SecurityContextHolder.getContext().setAuthentication(authentication);
			permissionService.addPermissionForUser(admin, BasePermission.ADMINISTRATION, admin.getUsername());

			String userUsername = "user";
			String userPassword = "user";
			userPassword = encoder.encode(userPassword);
			String userRole = "USER";
			String userEmail = "user@user.com";
			User user = User.builder().username(userUsername).password(userPassword).email(userEmail).role(userRole).displayName(userUsername).build();
			user.setEoName(userUsername);
			userRepository.save(user);
			permissionService.addPermissionForUser(user, BasePermission.ADMINISTRATION, user.getUsername());

			String groupName = "Private Test Group";
			String groupDescription = "This is a private group made for testing purposes.";
			Group.PrivacyPolicies policy = Group.PrivacyPolicies.PRIVATE;
			GroupDto groupDto = new GroupDto(groupName, groupDescription, policy.toString());
			groupService.createGroupWithAuthentication(groupDto, admin);

			String groupName2 = "Public Test Group";
			String groupDescription2 = "This is a public group made for testing purposes.";
			Group.PrivacyPolicies policy2 = Group.PrivacyPolicies.PUBLIC;
			GroupDto groupDto2 = new GroupDto(groupName2, groupDescription2, policy2.toString());
			groupService.createGroupWithAuthentication(groupDto2, admin);

			String eventName = "test event";
			String eventDescription = "this is an event meant for testing purposes.";
			double lat = 33.74518212210632;
			double lng = -84.38941955566408;
			EventOwner eventOwner = admin;
			Date beginDate = new Date();
			Calendar c = Calendar.getInstance();
			c.add(Calendar.HOUR, 1);
			Date endDate = c.getTime();
			MessageBoard messageBoardTestEvent = new MessageBoard();
			EventMessageBoardManager eventMessageBoardManager = new EventMessageBoardManager();
			Event testEvent = Event.builder().eventName(eventName).owner(eventOwner).description(eventDescription).lat(lat).lng(lng).beginDate(beginDate)
                    .endDate(endDate).eventAuthorization(Event.EventAuthorization.PUBLIC).eventCategory(Event.EventCategory.OTHER).messageBoardManager(eventMessageBoardManager).build();
            messageBoardTestEvent.setPrivacyPolicy(testEvent.getEventAuthorization() == Event.EventAuthorization.PUBLIC ? MessageBoard.PrivacyPolicies.PUBLIC : MessageBoard.PrivacyPolicies.PRIVATE);
			messageBoardTestEvent.setMessageBoardManager(eventMessageBoardManager);
			eventMessageBoardManager.setMessageBoard(messageBoardTestEvent);
			eventMessageBoardManager.setEvent(testEvent);
			eventRepository.save(testEvent);
			permissionService.addParentAclForEntity(messageBoardTestEvent, eventOwner);
			permissionService.addParentAclForEntity(messageBoardTestEvent, eventOwner);
		};
	}

	public static void main(String[] args) {
		SpringApplication.run(MapEventsAppApplication.class, args);
	}

}
