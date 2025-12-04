/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents the response from the DeepSeek AI chat completion API.
 * This class encapsulates the AI-generated response along with metadata
 * about the completion process and token usage statistics.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
public record DeepSeekResponse(
        String id,
        String model,
        List<Choice> choices,
        Usage usage
) {

    public record Choice(
            int index,
            Message message,
            @JsonProperty("finish_reason")
            String finishReason
    ) {
    }

    public record Message(
            String role,
            String content
    ) {
    }

    public record Usage(
            @JsonProperty("prompt_tokens")
            int promptTokens,

            @JsonProperty("completion_tokens")
            int completionTokens,

            @JsonProperty("total_tokens")
            int totalTokens // Good for monitoring costs
    ) {
    }
}