package com.lulski.aries.agentic;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

/**
 * Turns on Spring Framework's {@code @Retryable} / {@code @ConcurrencyLimit}
 * support, used by the board game service to retry irrelevant LLM answers.
 */
@Configuration(proxyBeanMethods = false)
@EnableResilientMethods
class AgenticConfiguration {
}
