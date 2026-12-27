package com.shubham.learn.ai.random.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class AiChatServiceImpl implements AiChatService {

    private final ChatModel chatModel;
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "You are a tutor";

    private static final String JSON_SCHEMA = """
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

    public AiChatServiceImpl(@Qualifier("openAiChatModel") ChatModel chatModel, ChatClient.Builder chatClientBuilder) {
        this.chatModel = chatModel;
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public String chatWithModel(String message) {
        List<Message> messages = List.of(
                new SystemMessage(SYSTEM_PROMPT),
                new UserMessage(message)
        );

        OpenAiChatModel.ResponseFormat responseFormat = buildResponseFormat();

        Prompt prompt = Prompt.builder()
                .messages(messages)
                .chatOptions(OpenAiChatOptions.builder()
                        .model("gpt-4o-mini")
                        .responseFormat(responseFormat)
                        .temperature(0.5)
                        .maxTokens(500)
                        .build())
                .build();

        return chatModel.call(prompt).getResult().getOutput().getText();
    }

    @Override
    public String chatWithClient(String message) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .options(OpenAiChatOptions.builder()
                        .model("gpt-4o-mini")
                        .responseFormat(buildResponseFormat())
                        .temperature(0.5)
                        .maxTokens(500))
                .call()
                .content();
    }

    @Override
    public Flux<String> streamChat(String message) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .options(OpenAiChatOptions.builder()
                        .model("gpt-4o-mini")
                        .responseFormat(buildResponseFormat())
                        .temperature(0.5)
                        .maxTokens(500))
                .stream()
                .content();
    }

    private OpenAiChatModel.ResponseFormat buildResponseFormat() {
        return OpenAiChatModel.ResponseFormat.builder()
                .type(OpenAiChatModel.ResponseFormat.Type.JSON_SCHEMA)
                .jsonSchema(JSON_SCHEMA)
                .build();
    }

}
