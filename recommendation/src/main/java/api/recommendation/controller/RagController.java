package api.recommendation.controller;

import api.recommendation.service.RagQuestionService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class RagController {
    private final RagQuestionService ragQuestionService;

    @GetMapping(value = "/rag", produces = MediaType.TEXT_PLAIN_VALUE)
    public String ask(@RequestParam("question") String question) {
        if (question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe uma pergunta.");
        }
        return ragQuestionService.askToRag(question.strip());
    }
}
