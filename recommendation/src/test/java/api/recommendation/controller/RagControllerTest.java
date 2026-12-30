package api.recommendation.controller;

import api.recommendation.rag.RagQuestionService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RagControllerTest {
    private final RagQuestionService rag = mock(RagQuestionService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new RagController(rag)).build();

    @Test
    void answersTrimmedQuestionAsPlainText() throws Exception {
        when(rag.askToRag("Qual produto?")).thenReturn("Fio dental.");
        mvc.perform(get("/rag").param("question", " Qual produto? "))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Fio dental."));
    }

    @Test
    void rejectsBlankQuestions() throws Exception {
        mvc.perform(get("/rag").param("question", " ")).andExpect(status().isBadRequest());
        verifyNoInteractions(rag);
    }
}
