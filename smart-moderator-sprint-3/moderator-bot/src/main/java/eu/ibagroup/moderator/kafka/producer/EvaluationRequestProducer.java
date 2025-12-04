/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.kafka.producer;

import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka producer for sending message evaluation requests.
 * Handles asynchronous sending of moderation requests to the evaluation service.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
public class EvaluationRequestProducer {

    private final KafkaTemplate<String, MessageEvaluationRequest> kafkaTemplate;

    private final String requestTopic;

    public EvaluationRequestProducer(
            KafkaTemplate<String, MessageEvaluationRequest> kafkaTemplate,
            @Value("${kafka.topics.message-evaluation-requests}")
            String requestTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.requestTopic = requestTopic;
    }

    public void sendEvaluationRequest(MessageEvaluationRequest request) {

        // Use chat ID as Kafka message key so all messages directed to the same partition and processed in order
        String key = request.getChatId().toString();

        kafkaTemplate.send(requestTopic, key, request)
                .thenAccept(result -> {
                    log.info("Successfully sent evaluation request for ID: {}, offset: {}",
                            request.getId(),
                            result.getRecordMetadata().offset());
                })
                .exceptionally(ex -> {
                    log.error("Failed to send evaluation request for ID: {}", request.getId(), ex);
                    return null;
                });
    }
}