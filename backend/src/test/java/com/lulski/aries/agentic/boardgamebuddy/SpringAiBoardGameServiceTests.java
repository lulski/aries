package com.lulski.aries.agentic.boardgamebuddy;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;

import com.lulski.aries.agentic.Answer;
import com.lulski.aries.agentic.Question;

/**
 * Calls the real OpenAI API, so it only runs when SPRING_AI_OPENAI_API_KEY is set.
 */
@ApplicationModuleTest
@EnabledIfEnvironmentVariable(named = "SPRING_AI_OPENAI_API_KEY", matches = ".+")
class SpringAiBoardGameServiceTests {

    @Autowired
    private BoardGameService boardGameService;

    @Autowired
    private ChatClient.Builder chatClientBuilder;

    private RelevancyEvaluator relevancyEvaluator;

    @BeforeEach
    void setup() {
        this.relevancyEvaluator = new RelevancyEvaluator(chatClientBuilder);
    }

    @Test
    @Disabled
    void evaluateRelevancy() {
        String userText = "Why is the sky blue";
        Question question = new Question(userText);

        Answer answer = boardGameService.askQuestion(question);
        EvaluationRequest evaluationRequest = new EvaluationRequest(userText, answer.answer());

        EvaluationResponse evaluationResponse = relevancyEvaluator.evaluate(evaluationRequest);

        Assertions.assertThat(evaluationResponse.isPass())
                .withFailMessage("""
                        ========================================
                          The answer "%s"
                          is not considered relevant to the question
                          "%s".
                        ========================================
                        """, answer.answer(), userText)
                .isTrue();
    }
}
