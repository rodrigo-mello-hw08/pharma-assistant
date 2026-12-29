package api.recommendation.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AiConfig {

    @Bean
    public ChatClient recommendationChatClient(ChatClient.Builder builder, AppProperties properties) {
        return builder.defaultSystem(properties.getCartRecommendationPrompt()).build();
    }
}
