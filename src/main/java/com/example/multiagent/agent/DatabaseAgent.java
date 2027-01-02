package com.example.multiagent.agent;

import com.example.multiagent.model.DatabaseDesign;
import com.example.multiagent.model.UserStories;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class DatabaseAgent {
    private final ChatClient client;

    public DatabaseAgent(@Qualifier("ollamaChatModel") ChatModel model,
            @Qualifier("promptSafetyAdvisor") Advisor promptSafetyAdvisor,
            @Qualifier("piiSafetyAdvisor") Advisor piiSafetyAdvisor) {
            this.client = ChatClient.builder(model)
            .defaultAdvisors(promptSafetyAdvisor, piiSafetyAdvisor)

            .defaultSystem("You are a database architect. Recommend a database engine, tables, and indexes.")
            .build();
    }

    public DatabaseDesign modelSchema(UserStories stories) {
        return client.prompt()
            .user("Design a database schema for these user stories:\n" + stories)
            .call()
            .entity(DatabaseDesign.class);
    }
}
