package com.desmond.mapeventsapp.service.event;

import com.desmond.mapeventsapp.service.EventService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class EventServiceTestConfiguration
{
    @Bean
    public EventService eventService()
    {
        return new EventService();
    }
}
