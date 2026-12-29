package api.recommendation;

import org.junit.jupiter.api.Test;
import api.recommendation.controller.RagController;
import api.recommendation.config.RagLoader;
import java.util.List;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.ai.openai.api-key=test-key")
class RecommendationApplicationTests {

	@MockitoBean
	private VectorStore vectorStore;

	@MockitoBean
	private ChatModel chatModel;

	@Autowired
	private RagController controller;

	@Autowired
	private RagLoader ragLoader;

	@Test
	void answersWithContentFromTheKnowledgeBase() throws Exception {
		Document oralHygiene = ragLoader.carregarTodos().stream()
				.filter(doc -> doc.getText().contains("# Higiene bucal"))
				.findFirst().orElseThrow();
		String question = "Quais itens têm funções complementares na higiene bucal?";
		String answer = "Escova de dentes, creme dental e fio dental.";
		when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(oralHygiene));
		when(chatModel.getOptions()).thenReturn(OpenAiChatOptions.builder().build());
		when(chatModel.call(any(Prompt.class))).thenReturn(
				new ChatResponse(List.of(new Generation(new AssistantMessage(answer)))));

		MockMvcBuilders.standaloneSetup(controller).build().perform(get("/rag").param("question", question))
				.andExpect(status().isOk()).andExpect(content().string(answer));
		ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
		verify(chatModel).call(prompt.capture());
		assertThat(prompt.getValue().getContents()).contains(question,
				"A escova de dentes, o creme dental e o fio dental possuem funções complementares");
	}

	@Test
	void rejectsMissingAndBlankQuestions() throws Exception {
		var mvc = MockMvcBuilders.standaloneSetup(controller).build();
		mvc.perform(get("/rag")).andExpect(status().isBadRequest());
		for (String question : List.of("", "   ")) {
			mvc.perform(get("/rag").param("question", question)).andExpect(status().isBadRequest());
		}
		verifyNoInteractions(chatModel);
	}

}
