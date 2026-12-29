package api.recommendation.service;

import api.recommendation.config.AppProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RagQuestionService {

    private final ChatClient chatClient;

    public RagQuestionService(ChatClient.Builder builder, VectorStore vectorStore, AppProperties appProperties) {
        QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(vectorStore).build();
        this.chatClient = builder
                .defaultSystem(appProperties.getRagPrompt())
                .defaultAdvisors(advisor)
                .build();
    }

    public String askToRag(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

}
