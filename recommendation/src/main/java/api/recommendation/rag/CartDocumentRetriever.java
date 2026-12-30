package api.recommendation.rag;

import api.recommendation.domain.Product;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CartDocumentRetriever {
    private final VectorStore store;

    public List<String> retrieveDocuments(List<Product> cart) {
        String query = cart.stream()
                .map(product -> String.join(" ", product.name(), Objects.toString(product.category()),
                        Objects.toString(product.activeIngredient(), "")))
                .collect(Collectors.joining("; "));
        return store.similaritySearch(query).stream().map(Document::getText).toList();
    }
}
