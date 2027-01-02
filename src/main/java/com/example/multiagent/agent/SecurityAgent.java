package com.example.multiagent.agent;

import com.example.multiagent.model.SecurityReview;
import com.example.multiagent.model.UserStories;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class SecurityAgent {
    private final ChatClient client;

       public SecurityAgent(@Qualifier("ollamaChatModel") ChatModel model,
            @Qualifier("promptSafetyAdvisor") Advisor promptSafetyAdvisor,
            @Qualifier("piiSafetyAdvisor") Advisor piiSafetyAdvisor) {
            this.client = ChatClient.builder(model)
            .defaultAdvisors(promptSafetyAdvisor, piiSafetyAdvisor)
            .defaultSystem("You are an application security architect. Identify auth mechanisms, threats, and mitigations.")
            .build();
    }

    public SecurityReview assess(UserStories stories) {
        return client.prompt()
            .user("Perform a security review for these user stories:\n" + stories)
            .call()
            .entity(SecurityReview.class);
    }
}
