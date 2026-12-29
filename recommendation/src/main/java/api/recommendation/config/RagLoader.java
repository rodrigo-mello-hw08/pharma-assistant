package api.recommendation.config;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
public class RagLoader {
    private final ResourcePatternResolver resources;

    public RagLoader(ResourcePatternResolver resources) {
        this.resources = resources;
    }

    public List<Document> carregarTodos() throws IOException {
        List<Document> documents = new ArrayList<>();
        for (Resource resource : resources.getResources("classpath*:rag/*/*.md")) {
            documents.addAll(new TextReader(resource).get());
        }
        return documents;
    }
}
