package api.recommendation.config.rag;

import api.recommendation.rag.RagLoader;
import api.recommendation.rag.DuplicateIngredientRules;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RagIngestionConfig {

    private final RagLoader ragLoader;
    private final DuplicateIngredientRules duplicateIngredientRules;
    private final VectorStore vectorStore;

    @Bean
    public ApplicationRunner carregarRagNaInicializacao() {
        return args -> {
            List<Document> documentos = ragLoader.carregarTodos();

            if (documentos == null || documentos.isEmpty()) {
                log.warn("Nenhum documento RAG encontrado para ingestão.");
                return;
            }

            duplicateIngredientRules.load(documentos);
            vectorStore.add(documentos);

            log.info("RAG carregado com sucesso. Total de documentos ingeridos: {}", documentos.size());
        };
    }
}
