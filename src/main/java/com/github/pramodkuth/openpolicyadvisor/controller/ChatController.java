package com.github.pramodkuth.openpolicyadvisor.controller;

import com.github.pramodkuth.openpolicyadvisor.model.TopicRequest;
import com.github.pramodkuth.openpolicyadvisor.model.UserPromptRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {
    private final ChatClient client;

    public ChatController(ChatClient client) {
        this.client = client;
    }

    @PostMapping("/prompt")
    public ResponseEntity<String> prompt(@RequestBody UserPromptRequest promptRequest) {
        String res = client.prompt(promptRequest.getPrompt()).call().content();
        return ResponseEntity.ok(res);

    }
    @PostMapping("/chat")
    public ResponseEntity<String> generalChat(@RequestBody UserPromptRequest promptRequest) {
        String res = client.prompt()
                .system("You are a helpful, concise assistant. Answer clearly in plain language.")
                .user(promptRequest.getPrompt())
                .call()
                .content();
        return ResponseEntity.ok(res);
    }

    @PostMapping("/summarize")
    public ResponseEntity<String> explainTopic(@RequestBody TopicRequest request) {
        String res = client.prompt()
                .user(u -> u.text("Explain {topic} in 3 bullet points tailored for a {audience}.")
                        .param("topic", request.topic())
                        .param("audience", request.audience()))
                .options(org.springframework.ai.ollama.api.OllamaChatOptions.builder()
                        .temperature(request.creativity() != null ? request.creativity() : 0.7)
                        .build())
                .call()
                .content();
        return ResponseEntity.ok(res);
    }


    @PostMapping("/summarize-pii")
    public ResponseEntity<String> explainTopic(
            @RequestHeader(value = "X-User-Role", defaultValue = "VIEWER") String role,
            @RequestBody TopicRequest request) {

        String res = client.prompt()
                .advisors(spec -> spec
                        .param("userRole", role)
                        .param("topic", request.topic()))
                .user(u -> u.text("Explain {topic} in 3 bullet points tailored for a {audience}.")
                        .param("topic", request.topic())
                        .param("audience", request.audience()))
                .options(org.springframework.ai.ollama.api.OllamaChatOptions.builder()
                        .temperature(request.creativity() != null ? request.creativity() : 0.7)
                        .build())
                .call()
                .content();

        return ResponseEntity.ok(res);
    }

}
