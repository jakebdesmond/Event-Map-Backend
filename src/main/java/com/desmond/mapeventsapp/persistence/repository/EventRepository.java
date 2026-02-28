package com.desmond.mapeventsapp.persistence.repository;

import com.desmond.mapeventsapp.persistence.entity.Event;
import com.desmond.mapeventsapp.persistence.entity.EventOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event>
{
    List<Event> findByOwner(EventOwner owner);

    @Transactional
    void deleteByEndDateBefore(Date expiryDate);
}
