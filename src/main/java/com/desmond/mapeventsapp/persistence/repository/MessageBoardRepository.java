package com.desmond.mapeventsapp.persistence.repository;

import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import org.springframework.data.repository.CrudRepository;

public interface MessageBoardRepository extends CrudRepository<MessageBoard, Long>
{

}
