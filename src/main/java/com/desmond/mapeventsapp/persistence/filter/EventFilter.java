package com.desmond.mapeventsapp.persistence.filter;

import com.desmond.mapeventsapp.persistence.filter.exception.StartsBeforeBeforeStartsAfterException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.*;

@EqualsAndHashCode
@ToString
@Data
@AllArgsConstructor
public class EventFilter
{
    public static final String VALUE = "value";
    public static final String STARTS_AFTER = "startsAfter";
    public static final String STARTS_BEFORE = "startsBefore";

    public enum FilterTypes
    {
        CATEGORY,
        NAME,
        DATE_RANGE
    }

    private FilterTypes filterType;
    private Map<String, String> filterValues;

    public static EventFiltersHolder createFilterHolder(List<String> categories, String name, String startsAfter, String startsBefore) throws StartsBeforeBeforeStartsAfterException
    {
        List<EventFilter> filterList = new ArrayList<>();
        EventFiltersHolder eventFiltersHolder = new EventFiltersHolder(filterList);
        if(categories != null)
        {
            for(String category : categories)
            {
                eventFiltersHolder.setHasCategories(true);
                Map<String, String> categoryFilterValues = new HashMap<>();
                categoryFilterValues.put(VALUE, category);
                EventFilter eventFilter = new EventFilter(FilterTypes.CATEGORY, categoryFilterValues);
                filterList.add(eventFilter);
            }
        }
        if(name != null)
        {
            Map<String, String> nameFilterValues = new HashMap<>();
            nameFilterValues.put(VALUE, name);
            EventFilter eventFilter = new EventFilter(FilterTypes.NAME, nameFilterValues);
            filterList.add(eventFilter);
        }
        if(startsAfter != null && startsBefore != null)
        {
            Date startsAfterD = new Date(startsAfter);
            Date startsBeforeD = new Date(startsBefore);
            if(startsBeforeD.before(startsAfterD))
            {
                throw new StartsBeforeBeforeStartsAfterException("startsBefore cannot be before startsAfter.");
            }
            Map<String, String> startFilterValues = new HashMap<>();
            startFilterValues.put(STARTS_AFTER, startsAfter);
            startFilterValues.put(STARTS_BEFORE, startsBefore);
            EventFilter eventFilter = new EventFilter(FilterTypes.DATE_RANGE, startFilterValues);
            filterList.add(eventFilter);
        }
        return eventFiltersHolder;
    }
}
