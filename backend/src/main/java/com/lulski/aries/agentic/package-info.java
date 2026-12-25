/**
 * LLM-backed ("agentic") features built on Spring AI. Formerly the standalone
 * {@code laura} project.
 * <p>
 * The module's public API is the {@link com.lulski.aries.agentic.Question} /
 * {@link com.lulski.aries.agentic.Answer} pair. Everything in
 * {@code boardgamebuddy} is internal to this module.
 * <p>
 * Talks to OpenAI through {@code spring-ai-starter-model-openai}; the API key
 * comes from the {@code SPRING_AI_OPENAI_API_KEY} environment variable.
 */
@ApplicationModule(displayName = "Agentic")
package com.lulski.aries.agentic;

import org.springframework.modulith.ApplicationModule;
