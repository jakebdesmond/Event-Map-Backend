package com.desmond.mapeventsapp.persistence.specification;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.filter.EventFilter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.Date;

/*
 * we handle EventSpecification as a single entity because multiple can be concatenated together to form a Specification<Event>
 * in such a case, toPredicate will be called for each EventSpecification
 */
@AllArgsConstructor
@NoArgsConstructor
public class EventSpecification implements Specification<Event>
{
    @Getter
    private EventFilter eventFilter;

    @Override
    public Predicate toPredicate (Root<Event> root, CriteriaQuery<?> query, CriteriaBuilder builder)
    {
        switch(eventFilter.getFilterType()) {
            case CATEGORY:
                return builder.equal(root.get("eventCategory"), Event.EventCategory.valueOf(eventFilter.getFilterValues().get(EventFilter.VALUE)));

            case NAME:
                String expression = eventFilter.getFilterValues().get(EventFilter.VALUE) + "%";
                return builder.like(root.get("eventName"), expression);

            case DATE_RANGE:
                Date qStart = new Date(eventFilter.getFilterValues().get(EventFilter.STARTS_AFTER));
                Date qEnd = new Date(eventFilter.getFilterValues().get(EventFilter.STARTS_BEFORE));
                Predicate endDateGeQStart = builder.greaterThanOrEqualTo(root.get("endDate"), qStart);
                Predicate startDateLeQEnd = builder.lessThanOrEqualTo(root.get("beginDate"), qEnd);
                return builder.and(endDateGeQStart, startDateLeQEnd);
        }
        return null;
    }
}
