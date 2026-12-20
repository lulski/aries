package com.lulski.aries.agentic.boardgamebuddy;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.TestPropertySource;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.lulski.aries.agentic.Question;

/**
 * Bootstraps only the agentic module and points Spring AI at a WireMock
 * stand-in for the OpenAI API.
 */
@ApplicationModuleTest
@TestPropertySource(properties = {
        "spring.ai.openai.base-url=${openai.base.url}",
        "spring.ai.openai.api-key=test-key"
})
@EnableWireMock(@ConfigureWireMock(baseUrlProperties = "openai.base.url"))
class SpringAiBoardGameServiceWireMockTests {

    @Value("classpath:/agentic/openai-chat-completion.json")
    Resource respResource;

    @Autowired
    SpringAiBoardGameService boardGameService;

    @BeforeEach
    void setup() throws IOException {
        var cannedResponse = respResource.getContentAsString(StandardCharsets.UTF_8);
        WireMock.stubFor(
                WireMock.post("/chat/completions")
                        .willReturn(WireMock.aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody(cannedResponse)));
        WireMock.stubFor(
                WireMock.post("/chat/completions")
                        .withRequestBody(WireMock.containing("Query:"))
                        .willReturn(WireMock.aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody(chatCompletion("YES"))));
    }

    @Test
    void testAskQuestion() {
        var answer = boardGameService.askQuestion(new Question("what is the capital of France?"));
        Assertions.assertThat(answer).isNotNull();
        Assertions.assertThat(answer.answer()).isEqualTo("Paris");
    }

    @Test
    void testRetryable() {
        var question = new Question("this should retry right?");
        WireMock.stubFor(
                WireMock.post("/chat/completions")
                        .withRequestBody(WireMock.containing("Query:"))
                        .withRequestBody(WireMock.containing(question.question()))
                        .willReturn(WireMock.aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody(chatCompletion("NO"))));

        assertThrows(
                AnswerNotRelevantException.class,
                () -> boardGameService.askQuestion(question));

        // askQuestion() makes 2 LLM calls (prompt + relevancy check) and
        // @Retryable(maxRetries = 2) runs it 3 times in total: 3 x 2 = 6 calls.
        WireMock.verify(6, WireMock.postRequestedFor(WireMock.urlEqualTo("/chat/completions")));
    }

    private String chatCompletion(String content) {
        return """
                {
                  "id": "chatcmpl-test",
                  "object": "chat.completion",
                  "created": 0,
                  "model": "test",
                  "choices": [{
                    "index": 0,
                    "message": {"role": "assistant", "content": "%s"},
                    "finish_reason": "stop"
                  }]
                }
                """.formatted(content);
    }
}
