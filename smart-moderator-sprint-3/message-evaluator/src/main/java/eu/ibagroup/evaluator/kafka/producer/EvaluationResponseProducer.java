package eu.ibagroup.evaluator.kafka.producer;

import eu.ibagroup.common.kafka.MessageEvaluationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EvaluationResponseProducer {

    private final KafkaTemplate<String, MessageEvaluationResponse> kafkaTemplate;

    private final String requestTopic;

    public EvaluationResponseProducer(
            KafkaTemplate<String, MessageEvaluationResponse> kafkaTemplate,
            @Value("${kafka.topics.message-evaluation-responses}")
            String requestTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.requestTopic = requestTopic;
    }

    public void sendEvaluationResponse(MessageEvaluationResponse response) {

        // Use chat ID as Kafka message key so all messages directed to the same partition and processed in order
        String key = response.getChatId().toString();

        kafkaTemplate.send(requestTopic, key, response)
                .thenAccept(result ->
                        log.info(
                                "Successfully sent evaluation response for ID: {}, offset: {}",
                                response.getId(),
                                result.getRecordMetadata().offset())
                )
                .exceptionally(ex -> {
                    log.error("Failed to send evaluation response for ID: {}", response.getId(), ex);
                    return null;
                });
    }
}
