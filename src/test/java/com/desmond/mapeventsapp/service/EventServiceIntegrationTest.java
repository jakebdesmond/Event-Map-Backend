package com.desmond.mapeventsapp.service;

import com.desmond.mapeventsapp.helpers.EventGenerator;
import com.desmond.mapeventsapp.helpers.UserGenerator;
import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.dto.UserDto;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.EventOwner;
import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.persistence.filter.EventFilter;
import com.desmond.mapeventsapp.persistence.filter.EventFiltersHolder;
import com.desmond.mapeventsapp.persistence.filter.exception.StartsBeforeBeforeStartsAfterException;
import com.desmond.mapeventsapp.persistence.repository.EventMessageBoardManagerRepository;
import com.desmond.mapeventsapp.persistence.repository.EventRepository;
import com.desmond.mapeventsapp.persistence.repository.MessageBoardRepository;
import com.desmond.mapeventsapp.persistence.repository.UserRepository;
import com.desmond.mapeventsapp.security.PermissionService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/* Reason for EventService Integration tests
 * 1. test filtering using specifications
 */
@RunWith(SpringRunner.class)
@DataJpaTest
@ActiveProfiles("test")
public class EventServiceIntegrationTest
{
    @TestConfiguration
    static class EventServiceTestConfiguration
    {
        @Bean
        public EventService eventService()
        {
            return new EventService();
        }
    }

    @Autowired
    private EventService eventService;

    @MockBean
    private GroupService groupService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageBoardRepository messageBoardRepository;

    @Autowired
    private EventMessageBoardManagerRepository eventMessageBoardManagerRepository;

    @MockBean
    private FileService fileService;

    @MockBean
    private AclPermissionEvaluator permissionEvaluator;

    @MockBean
    private PermissionService permissionService;

    @MockBean
    private NotificationService notificationService;

    private User user;

    private User createUser()
    {
        UserDto userDto = UserGenerator.generateUserDto();
        User newUser = new User(userDto);
        return userRepository.save(newUser);
    }

    // consolidate this with how its done in EventService...
    private Event createEventAndSave(EventOwner eventOwner, Event.EventCategory eventCategory)
    {
        EventDto dto1 = EventGenerator.createEventDtoWithCategory(eventCategory);
        return createEventAndSave(dto1, eventOwner);
    }

    private Event createEventAndSave(EventDto dto, EventOwner eventOwner)
    {
        return EventService.saveEvent(dto, eventOwner, eventRepository, permissionService);
    }

    @Before
    public void setup()
    {
        //store 2 events in the db
        user = createUser();
        createEventAndSave(user, Event.EventCategory.OTHER);
        createEventAndSave(user, Event.EventCategory.DRINKS);
    }

    //ES7
    @Test
    public void testNoFilters()
    {
        List<EventFilter> eventFilters = new ArrayList<>();
        EventFiltersHolder eventFiltersHolder = new EventFiltersHolder(eventFilters);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES8
    @Test
    public void testZeroCategories() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new ArrayList<>();
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES9
    @Test
    public void testZeroMatchOneCategory() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.LITERATURE.toString());
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES10
    @Test
    public void testOneMatchOneCategory() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.OTHER.toString());
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES11
    @Test
    public void testTwoMatchOneCategory() throws StartsBeforeBeforeStartsAfterException
    {
        createEventAndSave(user, Event.EventCategory.DRINKS);

        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.DRINKS.toString());
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES12
    @Test
    public void testZeroMatchTwoCategories() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.LITERATURE.toString());
        categories.add(Event.EventCategory.DANCE.toString());
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES13
    @Test
    public void testOneMatchTwoCategories() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.LITERATURE.toString());
        categories.add(Event.EventCategory.OTHER.toString());
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES14
    @Test
    public void testTwoMatchTwoCategories() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.DRINKS.toString());
        categories.add(Event.EventCategory.OTHER.toString());
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES15
    @Test
    public void testEmptyName() throws StartsBeforeBeforeStartsAfterException
    {
        String name = "";
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES16
    @Test
    public void testZeroMatchNonEmptyName() throws StartsBeforeBeforeStartsAfterException
    {
        String name = "a65s5d4f23fadbasd";
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES17
    @Test
    public void testZeroMatchNonEmptyNameMiddle() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        String name = allEvents.get(0).getEventName().substring(1);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES18
    @Test
    public void testOneMatchNonEmptyNameStart() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        String eventName = allEvents.get(0).getEventName();
        String name = eventName.substring(0, eventName.length() - 2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES19
    @Test
    public void testZeroMatchNonEmptyNameFull() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        String name = allEvents.get(0).getEventName();
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES20
    @Test
    public void testZeroMatchDatesBeforeStart() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event event = allEvents.get(0);
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN);
        Date startsBefore = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES21
    @Test
    public void testZeroMatchDatesAfterEnd() throws StartsBeforeBeforeStartsAfterException
    {
        int mod = 1000 * 60 * 60;
        List<Event> allEvents = eventRepository.findAll();
        Event event = allEvents.get(0);
        Date startsAfter = new Date(event.getEndDate().getTime() + EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() + EventGenerator.TIME_BETWEEN);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES22
    @Test
    public void testTwoMatchStartBeforeStartEndAfterStart() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event event = allEvents.get(0);
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES23
    @Test
    public void testTwoMatchStartBeforeStartEndAfterEnd() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event event = allEvents.get(0);
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() + EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES24
    @Test
    public void testTwoMatchStartAfterStartEndBeforeEnd() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event event = allEvents.get(0);
        Date startsAfter = new Date(event.getBeginDate().getTime() + EventGenerator.TIME_BETWEEN/4);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES25
    @Test
    public void testTwoMatchStartAfterStartEndAfterEnd() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event event = allEvents.get(0);
        Date startsAfter = new Date(event.getBeginDate().getTime() + EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() + EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(2, events.size());
    }

    //ES26
    @Test(expected = StartsBeforeBeforeStartsAfterException.class)
    public void testStartsBeforeBeforeStartsAfterException() throws StartsBeforeBeforeStartsAfterException
    {
        Date startsAfter = new Date();
        Date startsBefore = new Date(startsAfter.getTime() - EventGenerator.TIME_BETWEEN);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, null, startsAfter.toString(), startsBefore.toString());
        eventService.findAllEventsWithFilter(eventFiltersHolder);
    }

    //ES27
    @Test
    public void testOneCategoryMatchOneNameMatchTheOther() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        List<String> categories = new ArrayList<>();
        categories.add(allEvents.get(0).getEventCategory().toString());
        String name = allEvents.get(1).getEventName();
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES28
    @Test
    public void testOneCategoryMatchOneNameMatchTheSame() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        List<String> categories = new ArrayList<>();
        categories.add(allEvents.get(0).getEventCategory().toString());
        String name = allEvents.get(0).getEventName();
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES29
    @Test
    public void testTwoCategoryMatchOneNameMatchTheOther() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        List<String> categories = new ArrayList<>();
        categories.add(allEvents.get(0).getEventCategory().toString());
        categories.add(Event.EventCategory.LITERATURE.toString());
        String name = allEvents.get(1).getEventName();
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES30
    @Test
    public void testTwoCategoryMatchOneNameMatchTheSame() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        List<String> categories = new ArrayList<>();
        categories.add(allEvents.get(0).getEventCategory().toString());
        categories.add(Event.EventCategory.LITERATURE.toString());
        String name = allEvents.get(0).getEventName();
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, name, null, null);
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    private Event addAnotherEventWithTime(Event existingEvent)
    {
        Date startDate = new Date(existingEvent.getBeginDate().getTime() + EventGenerator.TIME_BETWEEN*2);
        Date endDate = new Date(existingEvent.getEndDate().getTime() + EventGenerator.TIME_BETWEEN*2);
        EventDto dto = EventGenerator.createEventDtoWithDates(Event.EventCategory.ART, startDate, endDate);
        return createEventAndSave(dto, user);
    }

    //ES31
    @Test
    public void testOneCategoryMatchOneDateMatchTheOther() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event existingEvent = allEvents.get(0);
        Event event = addAnotherEventWithTime(existingEvent);

        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.DRINKS.toString());
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES32
    @Test
    public void testOneCategoryMatchOneDateMatchTheSame() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event existingEvent = allEvents.get(0);
        Event event = addAnotherEventWithTime(existingEvent);

        List<String> categories = new ArrayList<>();
        categories.add(event.getEventCategory().toString());
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES33
    @Test
    public void testTwoCategoryMatchOneDateMatchTheOther() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event existingEvent = allEvents.get(0);
        Event event = addAnotherEventWithTime(existingEvent);

        List<String> categories = new ArrayList<>();
        categories.add(Event.EventCategory.DRINKS.toString());
        categories.add(Event.EventCategory.CELEBRATION.toString());
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES34
    @Test
    public void testTwoCategoryMatchOneDateMatchTheSame() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event existingEvent = allEvents.get(0);
        Event event = addAnotherEventWithTime(existingEvent);

        List<String> categories = new ArrayList<>();
        categories.add(event.getEventCategory().toString());
        categories.add(Event.EventCategory.CELEBRATION.toString());
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, null, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES35
    @Test
    public void testNameMatchOneDateMatchTheOther() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event existingEvent = allEvents.get(0);
        Event event = addAnotherEventWithTime(existingEvent);

        String name = existingEvent.getEventName();
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, name, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(0, events.size());
    }

    //ES36
    @Test
    public void testNameMatchOneDateMatchTheSame() throws StartsBeforeBeforeStartsAfterException
    {
        List<Event> allEvents = eventRepository.findAll();
        Event existingEvent = allEvents.get(0);
        Event event = addAnotherEventWithTime(existingEvent);

        String name = event.getEventName();
        Date startsAfter = new Date(event.getBeginDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        Date startsBefore = new Date(event.getEndDate().getTime() - EventGenerator.TIME_BETWEEN/2);
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(null, name, startsAfter.toString(), startsBefore.toString());
        List<Event> events = eventService.findAllEventsWithFilter(eventFiltersHolder);
        assertEquals(1, events.size());
    }

    //ES37
    @Test
    public void testZeroOwnedEvents()
    {
        UserDto userDto = UserGenerator.generateUserDto();
        user = new User(userDto);
        userRepository.save(user);

        List<Event> events = eventService.findEventsByOwner(user);
        assertEquals(0, events.size());
    }

    //ES38
    @Test
    public void testOneOwnedEvents()
    {
        User newUser = createUser();
        EventDto dto = EventGenerator.createEventDtoWithCategory(Event.EventCategory.OTHER);
        createEventAndSave(dto, newUser);

        List<Event> events = eventService.findEventsByOwner(newUser);
        assertEquals(1, events.size());
    }

    //ES39
    @Test
    public void testTwoOwnedEvents()
    {
        List<Event> events = eventService.findEventsByOwner(user);
        assertEquals(2, events.size());
    }

    //ES40
    @Test
    public void testTwoOwnedEventsUserNotNull()
    {
        User newUser = createUser();

        List<Event> events = eventService.findEventsByOwner(user);
        assertEquals(2, events.size());
    }

    private long nonexistantId(List<Event> events)
    {
        long nonexistentId = 0l;
        boolean foundNonExistentId = false;
        while(!foundNonExistentId)
        {
            boolean idExists = false;
            for(Event event : events)
            {
                if(event.getId() == nonexistentId)
                {
                    nonexistentId++;
                    idExists = true;
                    break;
                }
            }
            if(!idExists)
            {
                foundNonExistentId = true;
            }
        }
        return nonexistentId;
    }

/*
    //ES72
    @Test
    public void testDeleteExpiredEventsZeroEvents()
    {
        eventRepository.deleteAll();
        eventService.deleteExpiredEvents();
        assertEquals(0, eventRepository.findAll().size());
    }

    //ES73
    @Test
    public void testDeleteExpiredEventsOneEventZeroExpired()
    {
        eventRepository.deleteAll();
        Date now = new Date();
        Date eventStart = new Date(now.getTime());
        Date eventEnd = new Date(now.getTime() + EventGenerator.TIME_BETWEEN);
        EventDto eventDto = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStart, eventEnd);
        createEventAndSave(eventDto, user);
        eventService.deleteExpiredEvents();
        assertEquals(1, eventRepository.findAll().size());
    }

    //ES74
    @Test
    public void testDeleteExpiredEventsOneEventOneExpired()
    {
        eventRepository.deleteAll();
        Date now = new Date();
        Date eventStart = new Date(now.getTime() - EventGenerator.TIME_BETWEEN*2);
        Date eventEnd = new Date(now.getTime() - EventGenerator.TIME_BETWEEN);
        EventDto eventDto = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStart, eventEnd);
        createEventAndSave(eventDto, user);
        eventService.deleteExpiredEvents();
        assertEquals(0, eventRepository.findAll().size());
    }

    //ES75
    @Test
    public void testDeleteExpiredEventsTwoEventsZeroExpired()
    {
        eventRepository.deleteAll();
        Date now = new Date();
        Date eventStart = new Date(now.getTime());
        Date eventEnd = new Date(now.getTime() + EventGenerator.TIME_BETWEEN);
        EventDto eventDto1 = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStart, eventEnd);
        EventDto eventDto2 = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStart, eventEnd);
        createEventAndSave(eventDto1, user);
        createEventAndSave(eventDto2, user);
        eventService.deleteExpiredEvents();
        assertEquals(2, eventRepository.findAll().size());
    }

    //ES76
    @Test
    public void testDeleteExpiredEventsTwoEventsOneExpired()
    {
        eventRepository.deleteAll();
        Date now = new Date();
        Date eventStart = new Date(now.getTime());
        Date eventEnd = new Date(now.getTime() + EventGenerator.TIME_BETWEEN);
        Date eventStartExp = new Date(now.getTime() - EventGenerator.TIME_BETWEEN*2);
        Date eventEndExp = new Date(now.getTime() - EventGenerator.TIME_BETWEEN);
        EventDto eventDto1 = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStart, eventEnd);
        EventDto eventDto2 = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStartExp, eventEndExp);
        createEventAndSave(eventDto1, user);
        createEventAndSave(eventDto2, user);
        eventService.deleteExpiredEvents();
        assertEquals(1, eventRepository.findAll().size());
    }

    //ES77
    @Test
    public void testDeleteExpiredEventsTwoEventsTwoExpired()
    {
        eventRepository.deleteAll();
        Date now = new Date();
        Date eventStartExp = new Date(now.getTime() - EventGenerator.TIME_BETWEEN*2);
        Date eventEndExp = new Date(now.getTime() - EventGenerator.TIME_BETWEEN);
        EventDto eventDto1 = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStartExp, eventEndExp);
        EventDto eventDto2 = EventGenerator.createEventDtoWithDates(Event.EventCategory.LITERATURE, eventStartExp, eventEndExp);
        createEventAndSave(eventDto1, user);
        createEventAndSave(eventDto2, user);
        eventService.deleteExpiredEvents();
        assertEquals(0, eventRepository.findAll().size());
    }
    */
}
