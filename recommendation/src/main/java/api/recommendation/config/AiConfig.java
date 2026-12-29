package api.recommendation.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AiConfig {

    @Bean
    public ChatClient orquestradorChatClient(
            ChatClient.Builder chatClientBuilder,
            AppProperties appProperties,
            SyncMcpToolCallbackProvider toolCallbackProvider
    ) {
        return chatClientBuilder
                .defaultSystem(appProperties.getSystemPrompt())
                .defaultTools(toolCallbackProvider)
                .build();
    }
}
