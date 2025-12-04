/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a request to the DeepSeek AI chat completion API.
 * This class encapsulates all parameters needed to generate AI responses
 * for message evaluation and moderation tasks.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
public record DeepSeekRequest (

        String model,

        double temperature,

        List<Message> messages,

        @JsonProperty("max_tokens")
        int maxTokens,

        boolean stream
)
{
    public record Message(String role, String content) { }
}