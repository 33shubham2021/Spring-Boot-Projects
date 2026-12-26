package com.shubham.learn.ai.random.controller;

import com.shubham.learn.ai.random.service.ChatClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class ChatClientController {

    @Autowired
    ChatClientService chatClientService;

    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message){
        return chatClientService.chat(message);
    }
}
