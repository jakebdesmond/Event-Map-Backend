package com.desmond.mapeventsapp.controller;

import com.desmond.mapeventsapp.hateoas.MessageNodeResource;
import com.desmond.mapeventsapp.hateoas.MessageResource;
import com.desmond.mapeventsapp.persistence.dto.MessageDto;
import com.desmond.mapeventsapp.persistence.entity.Message;
import com.desmond.mapeventsapp.persistence.entity.messageboard.MessageBoard;
import com.desmond.mapeventsapp.persistence.entity.User;
import com.desmond.mapeventsapp.service.MessageBoardService;
import com.desmond.mapeventsapp.service.UserService;
import com.desmond.mapeventsapp.service.exception.UserDoesNotExistException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Resources;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import java.security.Principal;
import java.util.List;

@RestController
@Validated
@RequestMapping("/messageBoards")
@Slf4j
public class MessageBoardController
{
    @Autowired
    private MessageBoardService messageBoardService;

    @Autowired
    private UserService userService;

    @GetMapping("/{messageBoardId}/messages")
    public Resources<MessageNodeResource> messageTree(@PathVariable long messageBoardId) throws EntityNotFoundException
    {
        //need to enforce auth
        MessageBoard messageBoard = messageBoardService.findById(messageBoardId);
        List<MessageNodeResource> messageTree = messageBoardService.createTreeForMessageBoard(messageBoard);
        return new Resources<>(messageTree);
    }

    @PostMapping("/{messageBoardId}/messages")
    public MessageResource createMessage(@PathVariable long messageBoardId, @RequestBody @Valid MessageDto messageDto) throws EntityNotFoundException
    {
        User sessionUser = userService.findSessionUser();
        MessageBoard messageBoard = messageBoardService.findById(messageBoardId);
        Message message = messageBoardService.createMessage(messageDto, messageBoard, sessionUser);
        return new MessageResource(message);
    }
}
