/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Represents a request to the DeepSeek AI chat completion API.
 * This class encapsulates all parameters needed to generate AI responses
 * for message evaluation and moderation tasks.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Data
public class DeepSeekRequest {

    private String model = "deepseek-chat"; // a default model

    private double temperature = 0.0; // Lower temperature for more deterministic reasoning

    private List<Message> messages;

    @JsonProperty("max_tokens")
    private int maxTokens = 10; // Fewer tokens for budget control

    private boolean stream = false;

    public record Message(String role, String content) { }
}