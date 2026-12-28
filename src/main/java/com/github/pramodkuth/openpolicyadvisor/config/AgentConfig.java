package com.github.pramodkuth.openpolicyadvisor.config;

import com.github.pramodkuth.openpolicy.advisor.OpenPolicyAdvisor;
import com.github.pramodkuth.openpolicyadvisor.tools.UserTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public ChatClient chatClient(
            OllamaChatModel model,
            UserTools userTools,
            CallAdvisor promptSafetyAdvisor,
            CallAdvisor piiSafetyAdvisor) {
        return ChatClient.builder(model)
                .defaultAdvisors(promptSafetyAdvisor, piiSafetyAdvisor)
                .defaultTools(userTools)
                .build();
    }

    @Bean
    public CallAdvisor promptSafetyAdvisor(OpenPolicyAdvisor.Builder builder) {
        return builder.advisor("my-prompt-safety-advisor").build();
    }

    @Bean
    public CallAdvisor piiSafetyAdvisor(OpenPolicyAdvisor.Builder builder) {
        return builder.advisor("my-pii-safety-advisor").build();
    }
}
