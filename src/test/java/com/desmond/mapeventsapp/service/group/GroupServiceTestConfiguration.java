package com.desmond.mapeventsapp.service.group;

import com.desmond.mapeventsapp.service.GroupService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class GroupServiceTestConfiguration
{
    @Bean
    public GroupService groupService()
    {
        return new GroupService();
    }
}
