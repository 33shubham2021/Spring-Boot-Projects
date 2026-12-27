package com.shubham.learn.ai.random.service;

import reactor.core.publisher.Flux;

public interface AiChatService {

    String chatWithModel(String message);

    String chatWithClient(String message);

    Flux<String> streamChat(String message);

}
