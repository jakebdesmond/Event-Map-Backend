package com.desmond.mapeventsapp.persistence.specification;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.filter.EventFilter;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

//combines specifications
public class EventSpecificationBuilder
{
    private List<EventFilter> eventFilters;

    public EventSpecificationBuilder(List<EventFilter> eventFilters)
    {
        this.eventFilters = eventFilters;
    }

    /*
     * builds an EventSpecification based on my list of eventFilters
     * EventFilters of the same FilterType are added among themselves to the final spec in the OR configuration
     * EventFilters of differing FilterType are grouped and added to the final spec in the AND configuration
     */
    public Specification<Event> build()
    {
        Map<EventFilter.FilterTypes, List<EventFilter>> eventFilterMap = createEventFilterMap();
        List<Specification<Event>> filterTypeGroupSpecifications = new ArrayList<>();
        //loop through eventFilterMap
        for(Map.Entry<EventFilter.FilterTypes, List<EventFilter>> entry : eventFilterMap.entrySet())
        {
            List<EventFilter> filterTypeGroup = entry.getValue();
            Specification<Event> spec = orFilter(filterTypeGroup);
            filterTypeGroupSpecifications.add(spec);
        }

        Specification<Event> spec = andFilter(filterTypeGroupSpecifications);
        return spec;
    }

    //adds all EventSpecifications in the list to the specification in the AND configuration
    private Specification<Event> andFilter(List<Specification<Event>> specifications)
    {
        Specification<Event> spec = specifications.size() > 0 ? specifications.get(0) : null;
        if(spec == null)
        {
            return null;
        }

        for(int i = 1; i < specifications.size(); i++)
        {
            Specification<Event> filterTypeGroupSpecification = specifications.get(i);
            spec = Specification.where(spec).and(filterTypeGroupSpecification);
        }
        return spec;
    }

    //adds all EventFilters in the list to the specification in the OR configuration
    private Specification<Event> orFilter(List<EventFilter> eventFilters)
    {
        List<EventSpecification> eventSpecifications = new ArrayList<>();
        for(EventFilter eventFilter : eventFilters)
        {
            EventSpecification eventSpecification = new EventSpecification(eventFilter);
            eventSpecifications.add(eventSpecification);
        }

        Specification<Event> spec = eventSpecifications.size() > 0 ? eventSpecifications.get(0) : null;
        for(int i = 1; i < eventSpecifications.size(); i++)
        {
            EventSpecification eventSpecification = eventSpecifications.get(i);
            spec = Specification.where(spec).or(eventSpecification);
        }
        return spec;
    }

    private Map<EventFilter.FilterTypes, List<EventFilter>> createEventFilterMap()
    {
        Map<EventFilter.FilterTypes, List<EventFilter>> eventFilterMap = new HashMap<>();
        for(EventFilter.FilterTypes filterType : EventFilter.FilterTypes.values())
        {
            for(EventFilter eventFilter : eventFilters)
            {
                if(eventFilter.getFilterType() == filterType)
                {
                    if(!eventFilterMap.containsKey(filterType))
                    {
                        eventFilterMap.put(filterType, new ArrayList<>());
                    }
                    eventFilterMap.get(filterType).add(eventFilter);
                }
            }
        }
        return eventFilterMap;
    }
}
