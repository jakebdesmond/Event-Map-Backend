package com.desmond.mapeventsapp.helpers;

import com.desmond.mapeventsapp.persistence.filter.EventFilter;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class EventFilterGenerator
{
    public static EventFilter createEventFilter(String cat, String name, Date startsAfter, Date startsBefore)
    {
        Map<String, String> filterValues = new HashMap<>();
        EventFilter.FilterTypes filterType = null;
        if(cat != null)
        {
            filterType = EventFilter.FilterTypes.CATEGORY;
            filterValues.put(EventFilter.VALUE, cat);
        }
        else if(name != null)
        {
            filterType = EventFilter.FilterTypes.NAME;
            filterValues.put(EventFilter.VALUE, name);
        }
        else if(startsAfter != null && startsBefore != null)
        {
            filterType = EventFilter.FilterTypes.DATE_RANGE;
            filterValues.put(EventFilter.STARTS_AFTER, startsAfter.toString());
            filterValues.put(EventFilter.STARTS_BEFORE, startsBefore.toString());
        }
        return new EventFilter(filterType, filterValues);
    }
}
