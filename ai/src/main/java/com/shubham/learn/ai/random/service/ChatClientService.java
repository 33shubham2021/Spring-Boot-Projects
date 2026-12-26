package com.shubham.learn.ai.random.service;


import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatClientService {

    ChatModel chatModel;


    public ChatClientService(ChatModel chatModel){
        this.chatModel = chatModel;
        // currently there is only one implementation bean of ChatModel; OpenAIChatModel, so it will be injected here directly
        // TODO : How to integrate with more than one AI providers ? (use @Qualifier)
    }

    public String chat(String message){

        List<Message> messages = List.of (
                //new SystemMessage("You are a tutor. Respond in Json format"),
                new SystemMessage("You are a tutor"),
                new UserMessage(message)
        );

        String schema = """
                {
                  "type": "object",
                  "properties": {
                    "topic":       { "type": "string" },
                    "explanation": { "type": "string" },
                    "keyPoints":   { "type": "array", "items": { "type": "string" } },
                    "example":     { "type": "string" }
                  },
                  "required": ["topic", "explanation", "keyPoints", "example"],
                  "additionalProperties": false
                }
                """;

        OpenAiChatModel.ResponseFormat responseFormat = OpenAiChatModel.ResponseFormat.builder()
                .type(OpenAiChatModel.ResponseFormat.Type.JSON_SCHEMA)
                .jsonSchema(schema)
                .build();

        ChatOptions options = OpenAiChatOptions.builder()
                .model("gpt-4o-mini")
                .responseFormat(responseFormat)
                .temperature(0.5)
                .maxTokens(100)
                .build();


        Prompt prompt = Prompt.builder()
                .messages(messages)
                .chatOptions(options)
                .build();

        ChatResponse response = chatModel.call(prompt);


        return response.getResult().getOutput().getText();

    }
}
