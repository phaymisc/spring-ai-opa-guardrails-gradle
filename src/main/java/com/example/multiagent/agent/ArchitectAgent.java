package com.example.multiagent.agent;

import com.example.multiagent.model.ArchitectureSpec;
import com.example.multiagent.model.ReviewFeedback;
import com.example.multiagent.model.UserStories;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.ai.chat.model.ChatModel;

@Component
public class ArchitectAgent {
    private final ChatClient client;

// ArchitectAgent.java
public ArchitectAgent(@Qualifier("ollamaChatModel") ChatModel model,
            @Qualifier("promptSafetyAdvisor") Advisor promptSafetyAdvisor,
            @Qualifier("piiSafetyAdvisor") Advisor piiSafetyAdvisor) {
            this.client = ChatClient.builder(model)
            .defaultAdvisors(promptSafetyAdvisor, piiSafetyAdvisor)
        .defaultSystem("You are a principal software architect. Design REST APIs and note key trade-offs.")
        .build();
}

    public ArchitectureSpec design(UserStories stories) {
        return client.prompt()
            .user("Design a technical architecture for these stories:\n" + stories)
            .call()
            .entity(ArchitectureSpec.class);
    }

    public ArchitectureSpec revise(UserStories stories, ArchitectureSpec previousSpec, ReviewFeedback feedback) {
    return client.prompt()
        .user("""
            Revise your previous architecture to resolve all reviewer issues.
            User Stories: %s
            Previous Architecture: %s
            Reviewer Issues to Fix: %s
            """.formatted(stories, previousSpec, feedback.issues()))
        .call()
        .entity(ArchitectureSpec.class);
    }

}
