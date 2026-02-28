package com.desmond.mapeventsapp.persistence.repository;

import com.desmond.mapeventsapp.persistence.entity.messageboard.EventMessageBoardManager;
import org.springframework.data.repository.CrudRepository;

public interface EventMessageBoardManagerRepository extends CrudRepository<EventMessageBoardManager, Long>
{
}
