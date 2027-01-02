package com.example.multiagent.agent;

import com.example.multiagent.model.ArchitectureSpec;
import com.example.multiagent.model.ReviewFeedback;
import com.example.multiagent.model.UserStories;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class ReviewAgent {
    private final ChatClient client;

    public ReviewAgent(@Qualifier("ollamaChatModel") ChatModel model,
            @Qualifier("promptSafetyAdvisor") Advisor promptSafetyAdvisor,
            @Qualifier("piiSafetyAdvisor") Advisor piiSafetyAdvisor) {
            this.client = ChatClient.builder(model)
            .defaultAdvisors(promptSafetyAdvisor)
           .defaultSystem("""
                You are a strict principal security and architecture reviewer.
                Verify that the proposed architecture covers every user story, acceptance criterion,
                and Definition of Done item, and includes authentication and error handling.
                """)
            .build();
    }

    public ReviewFeedback review(UserStories stories, ArchitectureSpec spec) {
        return client.prompt()
            .user("User Stories:\n" + stories + "\n\nProposed Architecture:\n" + spec)
            .call()
            .entity(ReviewFeedback.class);
    }
}
