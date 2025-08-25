package com.examly.springapp.controller;

import com.examly.springapp.model.Message;
import com.examly.springapp.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/send")
    public Message sendMessage(@RequestParam Long senderId,
                               @RequestParam Long receiverId,
                               @RequestBody String content) {
        return messageService.sendMessage(senderId, receiverId, content);
    }

    @GetMapping("/chat/{user1Id}/{user2Id}")
    public List<Message> getChat(@PathVariable Long user1Id,
                                 @PathVariable Long user2Id) {
        return messageService.getChat(user1Id, user2Id);
    }
}
