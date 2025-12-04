/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.kafka.consumer;

import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import eu.ibagroup.evaluator.MessageEvaluator;
import eu.ibagroup.evaluator.kafka.producer.EvaluationResponseProducer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for message evaluation requests.
 * Listens to the evaluation requests topic, processes messages through the evaluator,
 * and handles the evaluation results.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
public class EvaluationRequestConsumer {

    @Getter // Required for {@link #consume(MessageEvaluationRequest)} method annotation
    private final String topicName;

    @Getter // Required for {@link #consume(MessageEvaluationRequest)} method annotation
    private final String groupId;

    private final MessageEvaluator evaluator;
    private final EvaluationResponseProducer responseProducer;

    public EvaluationRequestConsumer(
            @Value("${kafka.topics.message-evaluation-requests}") String topicName,
            @Value("${kafka.consumer.group-id}") String groupId,
            MessageEvaluator evaluator,
            EvaluationResponseProducer responseProducer) {
        this.topicName = topicName;
        this.groupId = groupId;
        this.evaluator = evaluator;
        this.responseProducer = responseProducer;
    }

    @KafkaListener(topics = "#{__listener.topicName}", groupId = "#{__listener.groupId}")
    public void consume(MessageEvaluationRequest request) {
        try {
            log.info("Received message {} from Kafka", request.getId());
            var result = evaluator.evaluate(request);
            log.info("Evaluation result: {}", result);

            // send to another Kafka topic, or persist, etc.
            responseProducer.sendEvaluationResponse(result);
        } catch (Exception e) {
            log.error("Error processing message {}: {}", request.getId(), e.getMessage(), e);
            throw e; // keep rethrowing so DefaultErrorHandler catches it
        }
    }
}