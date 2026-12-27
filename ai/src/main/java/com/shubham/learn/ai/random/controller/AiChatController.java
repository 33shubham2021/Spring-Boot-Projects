package com.shubham.learn.ai.random.controller;

import com.shubham.learn.ai.random.service.AiChatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @GetMapping("/chat")
    public String chatWithModel(@RequestParam("message") String message) {
        return aiChatService.chatWithModel(message);
    }

    @GetMapping("/v2/chat")
    public String chatWithClient(@RequestParam("message") String message) {
        return aiChatService.chatWithClient(message);
    }

}
