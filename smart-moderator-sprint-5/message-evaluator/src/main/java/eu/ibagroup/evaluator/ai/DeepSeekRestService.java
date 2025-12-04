/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.ai;

import eu.ibagroup.evaluator.EvaluatorException;
import eu.ibagroup.evaluator.mongo.repository.RuleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.List;

/**
 * Service that integrates with the DeepSeek AI model to evaluate chat messages.
 * Uses REST API calls to classify messages based on moderation rules stored in MongoDB.
 * If no rule is found for a chat, the message is accepted by default.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Slf4j
@Service("deepSeekRestEvaluator")
public class DeepSeekRestService extends AbstractAiMessageEvaluator {

    private final RestClient restClient;

    private final DeepSeekRestConfig restConfig;

    public DeepSeekRestService(
            DeepSeekRestConfig restConfig,
            RuleRepository ruleRepository,
            RestClient restClient
    ) {
        super(ruleRepository);
        this.restConfig = restConfig;
        this.restClient = restClient;
    }

    /**
     * Sends classification request to DeepSeek API.
     */
    public String classify(String rule, String text) {

        DeepSeekRequest deepSeekRequest = getDeepSeekRequest(rule, text);

        log.info("Sending DeepSeek request to {}: {}", restConfig.getApiUrl(), deepSeekRequest);

        DeepSeekResponse response = requestDeepSeek(deepSeekRequest);

        log.info("Received DeepSeek response: {}", response);

        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new EvaluatorException("Empty response from DeepSeek API");
        }

        return response.choices().getFirst().message().content();

    }

    private DeepSeekResponse requestDeepSeek(DeepSeekRequest deepSeekRequest) {
        return restClient.post()
                .body(deepSeekRequest)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        (_, res) -> errorHandler(res, deepSeekRequest)
                )
                .body(DeepSeekResponse.class);
    }

    private static void errorHandler(ClientHttpResponse res, DeepSeekRequest deepSeekRequest) throws IOException {
        log.error("DeepSeek API returned {} for request {}", res.getStatusCode(), deepSeekRequest);
        throw new EvaluatorException("DeepSeek API error: " + res.getStatusCode());
    }

    private DeepSeekRequest getDeepSeekRequest(String rule, String text) {
        String userMessage = AIMessage.USER_MSG.formatted(rule, text);

        return new DeepSeekRequest(
                restConfig.getModel(),
                restConfig.getTemperature(),
                getMessages(userMessage),
                restConfig.getMaxTokens(),
                false
        );
    }

    private static List<DeepSeekRequest.Message> getMessages(String userMessage) {
        return List.of(
                new DeepSeekRequest.Message(AIMessage.SYSTEM_ROLE, AIMessage.SYSTEM_MSG),
                new DeepSeekRequest.Message(AIMessage.USER_ROLE, userMessage)
        );
    }

}