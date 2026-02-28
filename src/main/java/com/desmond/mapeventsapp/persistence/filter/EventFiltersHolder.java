package com.desmond.mapeventsapp.persistence.filter;

import lombok.Data;

import java.util.LinkedList;
import java.util.List;

@Data
public class EventFiltersHolder
{
    private List<EventFilter> eventFilterList;
    private boolean hasCategories;

    public EventFiltersHolder(List<EventFilter> eventFilterList)
    {
        this.eventFilterList = eventFilterList;
        hasCategories = false;
    }
}
