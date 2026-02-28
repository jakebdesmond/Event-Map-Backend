package com.desmond.mapeventsapp.persistence.filter;

import com.desmond.mapeventsapp.helpers.EventFilterGenerator;
import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.filter.exception.StartsBeforeBeforeStartsAfterException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
public class EventFilterTest
{
    private void testBase(List<String> categories, String name, Date startsAfter, Date startsBefore, boolean eHasCategories, List<EventFilter> eFilterList) throws StartsBeforeBeforeStartsAfterException
    {
        String saString = startsAfter != null ? startsAfter.toString() : null;
        String sbString = startsBefore != null ? startsBefore.toString() : null;
        EventFiltersHolder eventFiltersHolder = EventFilter.createFilterHolder(categories, name, saString, sbString);
        assertTrue(eventFilterListsAreEqual(eFilterList, eventFiltersHolder.getEventFilterList()));
        assertEquals(eHasCategories, eventFiltersHolder.isHasCategories());
    }

    private boolean eventFilterListsAreEqual(List<EventFilter> eFilterList1, List<EventFilter> eFilterList2)
    {
        for(EventFilter ef1 : eFilterList1)
        {
            boolean hasMatch = false;
            for(EventFilter ef2: eFilterList2)
            {
                if(ef1.equals(ef2))
                {
                    hasMatch = true;
                    break;
                }
            }
            if(!hasMatch)
            {
                return false;
            }
        }
        return true;
    }

    //EF1
    @Test
    public void noFilters() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = null;
        String name = null;
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF2
    @Test
    public void zeroCategories() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new LinkedList<>();
        String name = null;
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF3
    @Test
    public void oneCategory() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new LinkedList<>();
        Event.EventCategory cat1 = Event.EventCategory.DRINKS;
        categories.add(cat1.toString());
        String name = null;
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = true;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(cat1.toString(), null, null, null));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF4
    @Test
    public void twoCategoriesNoDupes() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new LinkedList<>();
        Event.EventCategory cat1 = Event.EventCategory.DRINKS;
        Event.EventCategory cat2 = Event.EventCategory.LITERATURE;
        categories.add(cat1.toString());
        categories.add(cat2.toString());
        String name = null;
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = true;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(cat1.toString(), null, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(cat2.toString(), null, null, null));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF5
    @Test
    public void twoCategoriesDupes() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new LinkedList<>();
        Event.EventCategory cat1 = Event.EventCategory.DRINKS;
        categories.add(cat1.toString());
        categories.add(cat1.toString());
        String name = null;
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = true;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(cat1.toString(), null, null, null));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF6
    @Test
    public void blankName() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = null;
        String name = "";
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(null, name, null, null));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF7
    @Test
    public void nonBlankName() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = null;
        String name = "test1234";
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(null, name, null, null));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF8
    @Test
    public void startsAfterBeforeStartsBefore() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = null;
        String name = null;
        Date startsAfter = new Date();
        Date startsBefore = new Date(startsAfter.getTime() + 1000);
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(null, null, startsAfter, startsBefore));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF9
    @Test
    public void startsAfterEqualsStartsBefore() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = null;
        String name = null;
        Date startsAfter = new Date();
        Date startsBefore = new Date(startsAfter.getTime());
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(null, null, startsAfter, startsBefore));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF10
    @Test(expected = StartsBeforeBeforeStartsAfterException.class)
    public void startsAfterAfterStartsBefore() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = null;
        String name = null;
        Date startsAfter = new Date();
        Date startsBefore = new Date(startsAfter.getTime() - 1000);
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(null, null, startsAfter, startsBefore));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF11
    @Test
    public void categoriesName() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new LinkedList<>();
        Event.EventCategory cat1 = Event.EventCategory.DRINKS;
        Event.EventCategory cat2 = Event.EventCategory.LITERATURE;
        categories.add(cat1.toString());
        categories.add(cat2.toString());
        String name = "test1234";
        Date startsAfter = null;
        Date startsBefore = null;
        boolean eHasCategories = true;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(cat1.toString(), null, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(cat2.toString(), null, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(null, name, null, null));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF12
    @Test
    public void categoriesDate() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new LinkedList<>();
        Event.EventCategory cat1 = Event.EventCategory.DRINKS;
        Event.EventCategory cat2 = Event.EventCategory.LITERATURE;
        categories.add(cat1.toString());
        categories.add(cat2.toString());
        String name = null;
        Date startsAfter = new Date();
        Date startsBefore = new Date(startsAfter.getTime() + 1000);
        boolean eHasCategories = true;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(cat1.toString(), null, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(cat2.toString(), null, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(null, null, startsAfter, startsBefore));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF13
    @Test
    public void nameDate() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = null;
        String name = "test1234";
        Date startsAfter = new Date();
        Date startsBefore = new Date(startsAfter.getTime() + 1000);
        boolean eHasCategories = false;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(null, name, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(null, null, startsAfter, startsBefore));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }

    //EF14
    @Test
    public void categoriesNameDate() throws StartsBeforeBeforeStartsAfterException
    {
        List<String> categories = new LinkedList<>();
        Event.EventCategory cat1 = Event.EventCategory.DRINKS;
        Event.EventCategory cat2 = Event.EventCategory.LITERATURE;
        categories.add(cat1.toString());
        categories.add(cat2.toString());
        String name = "test1234";
        Date startsAfter = new Date();
        Date startsBefore = new Date(startsAfter.getTime() + 1000);
        boolean eHasCategories = true;
        List<EventFilter> eFilterList = new LinkedList<>();
        eFilterList.add(EventFilterGenerator.createEventFilter(cat1.toString(), null, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(cat2.toString(), null, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(null, name, null, null));
        eFilterList.add(EventFilterGenerator.createEventFilter(null, null, startsAfter, startsBefore));
        testBase(categories, name, startsAfter, startsBefore, eHasCategories, eFilterList);
    }
}
