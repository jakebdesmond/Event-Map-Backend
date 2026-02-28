package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.persistence.dto.EventDto;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.EventOwner;
import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class EventGenerator
{
    public static int TIME_BETWEEN = 1000 * 60 * 60;

    private static Event.EventCategory randomCategory()
    {
        Random random = new Random();
        int categoryPos = random.nextInt(Event.EventCategory.values().length);
        return Event.EventCategory.values()[categoryPos];
    }

    /*private static Event.EventAuthorization randomAuth()
    {
        Random random = new Random();
        int authPos = random.nextInt(Event.EventAuthorization.values().length);
        return Event.EventAuthorization.values()[authPos];
    }*/

    private static String randomGroupOrUser()
    {
        Random random = new Random();
        String[] arr = {"user", "group"};
        int pos = random.nextInt(arr.length);
        return arr[pos];
    }

    public static Event generateEvent(EventOwner eventOwner, MessageBoard messageBoard)
    {
        return generateEvent(eventOwner, messageBoard, Event.EventAuthorization.PUBLIC);
    }

    public static Event generateEvent(EventOwner eventOwner, MessageBoard messageBoard, Event.EventAuthorization eventAuthorization)
    {
        Event event = new Event(createEventDto(), eventOwner);
        EventMessageBoardManager eventMessageBoardManager = EventMessageBoardManager.builder()
                .event(event)
                .messageBoard(messageBoard)
                .build();
        event.setMessageBoardManager(eventMessageBoardManager);
        event.setEventAuthorization(eventAuthorization);
        return event;
    }

    private static EventDto eventDto(Event.EventCategory category, Date startDate, Date endDate)
    {
        Random random = new Random();
        String eventName = RandomStringUtils.randomAlphabetic(10);
        String eventDescription = RandomStringUtils.randomAlphabetic(10);
        double lat = random.nextLong();
        double lng = random.nextLong();
        //maybe randomize date values within a range
        String eventCategory = category.toString();
        String eventAuthorization = Event.EventAuthorization.PUBLIC.toString();
        String groupOrUserCreate = randomGroupOrUser();
        String nameForCreate = RandomStringUtils.randomAlphabetic(10);
        EventDto eventDto = new EventDto(eventName, eventDescription, lat, lng, startDate, endDate, eventCategory, eventAuthorization, groupOrUserCreate, nameForCreate);
        return eventDto;
    }

    public static EventDto createEventDto()
    {
        //maybe randomize date values within a range
        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + TIME_BETWEEN);
        Event.EventCategory eventCategory = randomCategory();
        return eventDto(eventCategory, startDate, endDate);
    }

    public static EventDto createEventDtoWithCategory(Event.EventCategory category)
    {
        //maybe randomize date values within a range
        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + TIME_BETWEEN);
        return eventDto(category, startDate, endDate);
    }

    public static EventDto createEventDtoWithDates(Event.EventCategory category, Date startDate, Date endDate)
    {
        return eventDto(category, startDate, endDate);
    }

    public static List<Event> createEventList(int eventCount)
    {
        List<Event> eventList = new ArrayList<>();
        for(int i = 0; i < eventCount; i++)
        {
            Event event = generateEvent(null, new MessageBoard(), Event.EventAuthorization.PUBLIC);
            event.setId(new Long(i));
            eventList.add(event);
        }
        return eventList;
    }
}
