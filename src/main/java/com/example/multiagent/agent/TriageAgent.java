package com.example.multiagent.agent;

import com.example.multiagent.model.TriageDecision;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class TriageAgent {
    private final ChatClient client;

    public TriageAgent(
            @Qualifier("ollamaChatModel") ChatModel model,
            @Qualifier("promptSafetyAdvisor") Advisor promptSafetyAdvisor,
            @Qualifier("piiSafetyAdvisor") Advisor piiSafetyAdvisor) {
        this.client = ChatClient.builder(model)
            .defaultSystem("You evaluate incoming software requests. Reject vague or non-technical asks.")
            .defaultAdvisors(promptSafetyAdvisor, piiSafetyAdvisor)
            .build();
    }

    public TriageDecision evaluate(String rawIdea) {
        return client.prompt()
            .user("Evaluate this request: " + rawIdea)
            .call()
            .entity(TriageDecision.class);
    }
}
