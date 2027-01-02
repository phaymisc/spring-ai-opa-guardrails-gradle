package com.example.multiagent.agent;

import com.example.multiagent.model.UserStories;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.ai.chat.model.ChatModel;

@Component
public class AnalystAgent {
    private final ChatClient client;

    // AnalystAgent.java
    public AnalystAgent(@Qualifier("ollamaChatModel") ChatModel model,
            @Qualifier("promptSafetyAdvisor") Advisor promptSafetyAdvisor,
            @Qualifier("piiSafetyAdvisor") Advisor piiSafetyAdvisor) {
            this.client = ChatClient.builder(model)
            .defaultAdvisors(promptSafetyAdvisor)
            .defaultSystem("You are a senior product analyst. Break feature ideas into clear Agile user stories.")
            .build();
    }

    public UserStories draftStories(String validatedIdea) {
        return client.prompt()
            .user("Create user stories, acceptance criteria, and a definition of done for: " + validatedIdea)
            .call()
            .entity(UserStories.class);
    }
}
