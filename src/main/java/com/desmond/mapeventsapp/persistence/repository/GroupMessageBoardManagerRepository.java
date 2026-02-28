package com.desmond.mapeventsapp.persistence.repository;

import com.desmond.mapeventsapp.persistence.entity.messageboard.GroupMessageBoardManager;
import org.springframework.data.repository.CrudRepository;

public interface GroupMessageBoardManagerRepository extends CrudRepository<GroupMessageBoardManager, Long>
{
}
