package api.recommendation.ai;

import api.recommendation.domain.Product;
import api.recommendation.domain.RecommendationChoice;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class RecommendationModelClient {
    private final ChatClient chat;
    private final ObjectMapper json;

    public RecommendationChoice requestChoice(List<Product> cart, List<Product> products, List<String> documents) {
        var context = Map.of("carrinho", cart, "catalogo", products, "documentos", documents);
        return chat.prompt().user(json.writeValueAsString(context)).call().entity(RecommendationChoice.class);
    }
}
