package com.lulski.aries.agentic.boardgamebuddy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.lulski.aries.agentic.Answer;
import com.lulski.aries.agentic.Question;

class AskControllerTest {

    private BoardGameService boardGameService;
    private WebTestClient webTestClient;

    @BeforeEach
    void setup() {
        boardGameService = Mockito.mock(BoardGameService.class);
        webTestClient = WebTestClient.bindToController(new AskController(boardGameService)).build();
    }

    @Test
    void returnsAnswerFromService() {
        when(boardGameService.askQuestion(any(Question.class))).thenReturn(new Answer("Paris"));

        webTestClient.post().uri(AskController.PATH_ASK)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new Question("what is the capital of France?"))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.answer").isEqualTo("Paris");
    }

    @Test
    void returnsFallbackWhenAnswerNotRelevant() {
        when(boardGameService.askQuestion(any(Question.class)))
                .thenThrow(new AnswerNotRelevantException("q", "a"));

        webTestClient.post().uri(AskController.PATH_ASK)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new Question("q"))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.answer").isEqualTo("cannot answer that question");
    }
}
